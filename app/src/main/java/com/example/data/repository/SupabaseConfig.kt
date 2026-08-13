package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.example.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

/**
 * Supabase Config & REST Client Helper
 * 
 * Supports configured Supabase URL & Anon Key or BuildConfig properties.
 * Provides fallback to local Room DB if Supabase URL is not configured or offline.
 */
object SupabaseConfig {
    private const val TAG = "SupabaseConfig"

    // Default Supabase Endpoint & Key (Configurable via UI or .env / Secrets)
    var supabaseUrl: String = try {
        // Read from BuildConfig if provided via .env
        val field = BuildConfig::class.java.getField("SUPABASE_URL")
        field.get(null) as? String ?: "https://your-supabase-project.supabase.co"
    } catch (e: Exception) {
        "https://your-supabase-project.supabase.co"
    }

    var supabaseKey: String = try {
        val field = BuildConfig::class.java.getField("SUPABASE_ANON_KEY")
        field.get(null) as? String ?: "YOUR_SUPABASE_ANON_KEY"
    } catch (e: Exception) {
        "YOUR_SUPABASE_ANON_KEY"
    }

    // Auth Session state
    var currentAccessToken: String? = null
    var currentAuthUserId: String? = null

    private val client by lazy { OkHttpClient() }
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    fun isConfigured(): Boolean {
        return supabaseUrl.startsWith("http") &&
                !supabaseUrl.contains("your-supabase-project") &&
                supabaseKey.length > 20
    }

    private fun getAuthHeader(): String {
        return currentAccessToken?.let { "Bearer $it" } ?: "Bearer $supabaseKey"
    }

    // ==========================================
    // 1. SUPABASE AUTH & PROFILES
    // ==========================================

    /**
     * Sign Up user with Supabase Auth & create profile row
     */
    suspend fun signUp(
        email: String,
        pass: String,
        fullName: String,
        phone: String,
        companyName: String = "",
        address: String = ""
    ): Result<Profile> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext Result.failure(IllegalStateException("Supabase URL ve Anon Key henüz yapılandırılmadı."))
        }

        try {
            val authBody = JSONObject().apply {
                put("email", email)
                put("password", pass)
                put("data", JSONObject().apply {
                    put("full_name", fullName)
                    put("phone", phone)
                })
            }

            val request = Request.Builder()
                .url("$supabaseUrl/auth/v1/signup")
                .addHeader("apikey", supabaseKey)
                .addHeader("Content-Type", "application/json")
                .post(authBody.toString().toRequestBody(JSON_MEDIA_TYPE))
                .build()

            val response = client.newCall(request).execute()
            val bodyString = response.body?.string() ?: ""
            response.close()

            if (!response.isSuccessful) {
                val errMsg = try { JSONObject(bodyString).optString("msg", bodyString) } catch (e: Exception) { bodyString }
                return@withContext Result.failure(Exception("Kayıt başarısız: $errMsg"))
            }

            val json = JSONObject(bodyString)
            val userObj = json.optJSONObject("user") ?: json
            val userId = userObj.optString("id")
            val token = json.optString("access_token").ifBlank { null }

            currentAuthUserId = userId
            currentAccessToken = token

            val profile = Profile(
                id = userId,
                fullName = fullName,
                phone = phone,
                email = email,
                companyName = companyName,
                address = address,
                role = UserRole.CUSTOMER
            )

            // Create Profile row in database
            upsertProfile(profile)

            Result.success(profile)
        } catch (e: Exception) {
            Log.e(TAG, "Error signing up to Supabase", e)
            Result.failure(e)
        }
    }

    /**
     * Sign In user with Supabase Auth
     */
    suspend fun signIn(email: String, pass: String): Result<Profile> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext Result.failure(IllegalStateException("Supabase URL ve Anon Key henüz yapılandırılmadı."))
        }

        try {
            val authBody = JSONObject().apply {
                put("email", email)
                put("password", pass)
            }

            val request = Request.Builder()
                .url("$supabaseUrl/auth/v1/token?grant_type=password")
                .addHeader("apikey", supabaseKey)
                .addHeader("Content-Type", "application/json")
                .post(authBody.toString().toRequestBody(JSON_MEDIA_TYPE))
                .build()

            val response = client.newCall(request).execute()
            val bodyString = response.body?.string() ?: ""
            response.close()

            if (!response.isSuccessful) {
                val errMsg = try { JSONObject(bodyString).optString("error_description", bodyString) } catch (e: Exception) { bodyString }
                return@withContext Result.failure(Exception("Giriş başarısız: $errMsg"))
            }

            val json = JSONObject(bodyString)
            val token = json.optString("access_token")
            val userObj = json.getJSONObject("user")
            val userId = userObj.getString("id")

            currentAccessToken = token
            currentAuthUserId = userId

            // Fetch profile from database
            val profile = fetchProfile(userId) ?: Profile(
                id = userId,
                fullName = userObj.optJSONObject("user_metadata")?.optString("full_name") ?: email.substringBefore("@"),
                phone = userObj.optJSONObject("user_metadata")?.optString("phone") ?: "",
                email = email,
                role = UserRole.CUSTOMER
            )

            Result.success(profile)
        } catch (e: Exception) {
            Log.e(TAG, "Error signing in to Supabase", e)
            Result.failure(e)
        }
    }

    /**
     * Sign out
     */
    fun signOut() {
        currentAccessToken = null
        currentAuthUserId = null
    }

    /**
     * Fetch user profile from Supabase profiles table
     */
    suspend fun fetchProfile(userId: String): Profile? = withContext(Dispatchers.IO) {
        if (!isConfigured()) return@withContext null

        try {
            val request = Request.Builder()
                .url("$supabaseUrl/rest/v1/profiles?id=eq.$userId")
                .addHeader("apikey", supabaseKey)
                .addHeader("Authorization", getAuthHeader())
                .addHeader("Accept", "application/json")
                .get()
                .build()

            val response = client.newCall(request).execute()
            val bodyString = response.body?.string() ?: ""
            response.close()

            if (!response.isSuccessful) return@withContext null

            val array = JSONArray(bodyString)
            if (array.length() == 0) return@withContext null

            val obj = array.getJSONObject(0)
            Profile(
                id = obj.getString("id"),
                fullName = obj.optString("full_name", ""),
                phone = obj.optString("phone", ""),
                email = obj.optString("email", ""),
                companyName = obj.optString("company_name", ""),
                address = obj.optString("address", ""),
                role = if (obj.optString("role", "CUSTOMER").equals("ADMIN", ignoreCase = true)) UserRole.ADMIN else UserRole.CUSTOMER
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching profile from Supabase", e)
            null
        }
    }

    /**
     * Upsert profile in Supabase profiles table
     */
    suspend fun upsertProfile(profile: Profile): Boolean = withContext(Dispatchers.IO) {
        if (!isConfigured()) return@withContext false

        try {
            val json = JSONObject().apply {
                put("id", profile.id)
                put("full_name", profile.fullName)
                put("phone", profile.phone)
                put("email", profile.email)
                put("company_name", profile.companyName)
                put("address", profile.address)
                put("role", profile.role.name)
            }

            val request = Request.Builder()
                .url("$supabaseUrl/rest/v1/profiles")
                .addHeader("apikey", supabaseKey)
                .addHeader("Authorization", getAuthHeader())
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "resolution=merge-duplicates")
                .post(json.toString().toRequestBody(JSON_MEDIA_TYPE))
                .build()

            val response = client.newCall(request).execute()
            val success = response.isSuccessful
            response.close()
            success
        } catch (e: Exception) {
            Log.e(TAG, "Error upserting profile in Supabase", e)
            false
        }
    }

    // ==========================================
    // 2. ORDERS & RELATED TABLES
    // ==========================================

    /**
     * Post complete order across orders, order_items, order_files, and order_status_history
     */
    suspend fun postOrderToSupabase(
        order: Order,
        items: List<OrderItem>,
        files: List<OrderFile>
    ): Boolean = withContext(Dispatchers.IO) {
        if (!isConfigured()) return@withContext false

        try {
            // 1. Post to 'orders' table
            val orderJson = JSONObject().apply {
                put("id", order.id)
                put("order_code", order.orderCode)
                if (order.userId.isNotBlank()) put("user_id", order.userId)
                put("customer_name", order.customerName)
                put("customer_phone", order.customerPhone)
                put("customer_email", order.customerEmail)
                put("company_name", order.companyName)
                put("address", order.address)
                put("status", order.status.name)
                put("customer_notes", order.customerNotes)
                put("total_price", order.totalPrice)
            }

            val orderReq = Request.Builder()
                .url("$supabaseUrl/rest/v1/orders")
                .addHeader("apikey", supabaseKey)
                .addHeader("Authorization", getAuthHeader())
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=minimal")
                .post(orderJson.toString().toRequestBody(JSON_MEDIA_TYPE))
                .build()

            val orderResp = client.newCall(orderReq).execute()
            val orderOk = orderResp.isSuccessful
            orderResp.close()

            if (!orderOk) {
                Log.e(TAG, "Failed to insert order into Supabase orders table")
                return@withContext false
            }

            // 2. Post items to 'order_items' table
            if (items.isNotEmpty()) {
                val itemsArray = JSONArray()
                items.forEach { item ->
                    itemsArray.put(JSONObject().apply {
                        put("id", item.id)
                        put("order_id", item.orderId)
                        put("service_id", item.serviceId)
                        put("service_name", item.serviceName)
                        put("category_name", item.categoryName)
                        put("quantity", item.quantity)
                        put("dimensions_text", item.dimensionsText)
                        put("configurations_json", item.configurationsJson)
                        put("item_notes", item.itemNotes)
                    })
                }

                val itemsReq = Request.Builder()
                    .url("$supabaseUrl/rest/v1/order_items")
                    .addHeader("apikey", supabaseKey)
                    .addHeader("Authorization", getAuthHeader())
                    .addHeader("Content-Type", "application/json")
                    .post(itemsArray.toString().toRequestBody(JSON_MEDIA_TYPE))
                    .build()

                val itemsResp = client.newCall(itemsReq).execute()
                itemsResp.close()
            }

            // 3. Post files to 'order_files' table
            if (files.isNotEmpty()) {
                val filesArray = JSONArray()
                files.forEach { file ->
                    filesArray.put(JSONObject().apply {
                        put("id", file.id)
                        put("order_id", file.orderId)
                        put("file_name", file.fileName)
                        put("file_uri", file.fileUri)
                        put("file_type", file.fileType)
                        put("file_size_text", file.fileSizeText)
                    })
                }

                val filesReq = Request.Builder()
                    .url("$supabaseUrl/rest/v1/order_files")
                    .addHeader("apikey", supabaseKey)
                    .addHeader("Authorization", getAuthHeader())
                    .addHeader("Content-Type", "application/json")
                    .post(filesArray.toString().toRequestBody(JSON_MEDIA_TYPE))
                    .build()

                val filesResp = client.newCall(filesReq).execute()
                filesResp.close()
            }

            // 4. Post initial history to 'order_status_history'
            val historyJson = JSONObject().apply {
                put("id", "hist_" + System.currentTimeMillis())
                put("order_id", order.id)
                put("status", order.status.name)
                put("note", "Sipariş oluşturuldu.")
                put("changed_by", "Müşteri")
            }

            val histReq = Request.Builder()
                .url("$supabaseUrl/rest/v1/order_status_history")
                .addHeader("apikey", supabaseKey)
                .addHeader("Authorization", getAuthHeader())
                .addHeader("Content-Type", "application/json")
                .post(historyJson.toString().toRequestBody(JSON_MEDIA_TYPE))
                .build()

            val histResp = client.newCall(histReq).execute()
            histResp.close()

            Log.d(TAG, "postOrderToSupabase completed successfully for order ${order.orderCode}")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error posting order to Supabase", e)
            false
        }
    }

    /**
     * Update order status, payment status, estimated delivery date & admin notes in Supabase
     */
    suspend fun updateOrderAdminDetails(
        orderId: String,
        newStatus: OrderStatus,
        paymentStatus: String,
        estimatedDeliveryDate: String,
        adminNotes: String,
        note: String,
        changedBy: String
    ): Boolean = withContext(Dispatchers.IO) {
        if (!isConfigured()) return@withContext false

        try {
            val json = JSONObject().apply {
                put("status", newStatus.name)
                put("payment_status", paymentStatus)
                put("estimated_delivery_date", estimatedDeliveryDate)
                put("admin_notes", adminNotes)
                put("updated_at", System.currentTimeMillis())
            }

            val request = Request.Builder()
                .url("$supabaseUrl/rest/v1/orders?id=eq.$orderId")
                .addHeader("apikey", supabaseKey)
                .addHeader("Authorization", getAuthHeader())
                .addHeader("Content-Type", "application/json")
                .patch(json.toString().toRequestBody(JSON_MEDIA_TYPE))
                .build()

            val response = client.newCall(request).execute()
            val success = response.isSuccessful
            response.close()

            if (success) {
                // Insert status history entry
                val histJson = JSONObject().apply {
                    put("id", "hist_" + System.currentTimeMillis())
                    put("order_id", orderId)
                    put("status", newStatus.name)
                    put("note", note.ifBlank { "Sipariş durumu ${newStatus.label} ($paymentStatus) olarak güncellendi." })
                    put("changed_by", changedBy)
                }

                val histReq = Request.Builder()
                    .url("$supabaseUrl/rest/v1/order_status_history")
                    .addHeader("apikey", supabaseKey)
                    .addHeader("Authorization", getAuthHeader())
                    .addHeader("Content-Type", "application/json")
                    .post(histJson.toString().toRequestBody(JSON_MEDIA_TYPE))
                    .build()

                val histResp = client.newCall(histReq).execute()
                histResp.close()
            }

            success
        } catch (e: Exception) {
            Log.e(TAG, "Error updating order admin details in Supabase", e)
            false
        }
    }

    /**
     * Update order status in Supabase orders & insert status history
     */
    suspend fun updateOrderStatus(orderId: String, newStatus: OrderStatus, note: String, changedBy: String): Boolean = withContext(Dispatchers.IO) {
        if (!isConfigured()) return@withContext false

        try {
            val json = JSONObject().apply {
                put("status", newStatus.name)
            }

            val request = Request.Builder()
                .url("$supabaseUrl/rest/v1/orders?id=eq.$orderId")
                .addHeader("apikey", supabaseKey)
                .addHeader("Authorization", getAuthHeader())
                .addHeader("Content-Type", "application/json")
                .patch(json.toString().toRequestBody(JSON_MEDIA_TYPE))
                .build()

            val response = client.newCall(request).execute()
            val success = response.isSuccessful
            response.close()

            if (success) {
                // Insert status history entry
                val histJson = JSONObject().apply {
                    put("id", "hist_" + System.currentTimeMillis())
                    put("order_id", orderId)
                    put("status", newStatus.name)
                    put("note", note.ifBlank { "Sipariş durumu ${newStatus.label} yapıldı." })
                    put("changed_by", changedBy)
                }

                val histReq = Request.Builder()
                    .url("$supabaseUrl/rest/v1/order_status_history")
                    .addHeader("apikey", supabaseKey)
                    .addHeader("Authorization", getAuthHeader())
                    .addHeader("Content-Type", "application/json")
                    .post(histJson.toString().toRequestBody(JSON_MEDIA_TYPE))
                    .build()

                val histResp = client.newCall(histReq).execute()
                histResp.close()
            }

            success
        } catch (e: Exception) {
            Log.e(TAG, "Error updating order status in Supabase", e)
            false
        }
    }
}

