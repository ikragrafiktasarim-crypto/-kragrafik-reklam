package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.DefaultDataSeed
import com.example.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class IkraRepository(private val db: AppDatabase, private val context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences("ikra_user_prefs", Context.MODE_PRIVATE)

    fun getActiveUserId(): String? {
        val id = prefs.getString("active_user_id", null)
        if (!id.isNullOrBlank()) {
            SupabaseConfig.currentAuthUserId = id
        }
        return id
    }

    fun setActiveUserId(userId: String?) {
        if (userId.isNullOrBlank()) {
            prefs.edit().remove("active_user_id").apply()
            SupabaseConfig.signOut()
        } else {
            prefs.edit().putString("active_user_id", userId).apply()
            SupabaseConfig.currentAuthUserId = userId
        }
    }

    val categories: Flow<List<ServiceCategory>> = db.categoryDao().getAllCategories()
    val activeCategories: Flow<List<ServiceCategory>> = db.categoryDao().getAllActiveCategories()
    val allServices: Flow<List<ServiceItem>> = db.serviceDao().getAllServices()
    val activeServices: Flow<List<ServiceItem>> = db.serviceDao().getAllActiveServices()
    val allOrders: Flow<List<Order>> = db.orderDao().getAllOrders()

    suspend fun seedInitialDataIfEmpty() = withContext(Dispatchers.IO) {
        val existingCats = db.categoryDao().getAllCategories().first()
        if (existingCats.isEmpty()) {
            db.categoryDao().insertCategories(DefaultDataSeed.categories)
            db.serviceDao().insertServices(DefaultDataSeed.services)
            db.serviceDao().insertServiceFields(DefaultDataSeed.serviceFields)

            // Seed demo order
            db.orderDao().insertOrder(DefaultDataSeed.demoOrder)
            db.orderDao().insertOrderItems(listOf(DefaultDataSeed.demoOrderItem))
            db.orderDao().insertOrderFiles(DefaultDataSeed.demoOrderFiles)
            DefaultDataSeed.demoStatusHistory.forEach {
                db.orderDao().insertStatusHistory(it)
            }
        }
    }

    fun getServicesForCategory(categoryId: String): Flow<List<ServiceItem>> {
        return db.serviceDao().getServicesForCategory(categoryId)
    }

    suspend fun getServiceById(serviceId: String): ServiceItem? {
        return db.serviceDao().getServiceById(serviceId)
    }

    fun getFieldsForService(serviceId: String): Flow<List<ServiceField>> {
        return db.serviceDao().getFieldsForService(serviceId)
    }

    /**
     * Generate unique order code e.g. IKR-2026-0002
     */
    suspend fun generateNextOrderCode(): String = withContext(Dispatchers.IO) {
        val count = db.orderDao().getAllOrders().first().size + 1
        val year = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())
        val numberPart = String.format(Locale.getDefault(), "%04d", count)
        "IKR-$year-$numberPart"
    }

    suspend fun createOrder(
        customerName: String,
        customerPhone: String,
        customerEmail: String,
        companyName: String,
        address: String,
        customerNotes: String,
        serviceItem: ServiceItem,
        categoryName: String,
        quantity: Int,
        dimensionsText: String,
        configurationsMap: Map<String, String>,
        fileAttachments: List<OrderFile>,
        userId: String = ""
    ): Order = withContext(Dispatchers.IO) {
        val orderId = "ord_" + UUID.randomUUID().toString().take(12)
        val orderCode = generateNextOrderCode()

        val order = Order(
            id = orderId,
            orderCode = orderCode,
            userId = userId,
            customerName = customerName,
            customerPhone = customerPhone,
            customerEmail = customerEmail,
            companyName = companyName,
            address = address,
            status = OrderStatus.RECEIVED,
            customerNotes = customerNotes,
            createdAt = System.currentTimeMillis()
        )

        val configJson = configurationsMap.entries.joinToString(
            prefix = "{",
            postfix = "}",
            separator = ","
        ) { "\"${it.key}\":\"${it.value}\"" }

        val orderItem = OrderItem(
            id = "itm_" + UUID.randomUUID().toString().take(12),
            orderId = orderId,
            serviceId = serviceItem.id,
            serviceName = serviceItem.name,
            categoryName = categoryName,
            quantity = quantity,
            dimensionsText = dimensionsText,
            configurationsJson = configJson,
            itemNotes = customerNotes
        )

        val mappedFiles = fileAttachments.map {
            it.copy(id = "file_" + UUID.randomUUID().toString().take(12), orderId = orderId)
        }

        val history = OrderStatusHistory(
            id = "hist_" + UUID.randomUUID().toString().take(12),
            orderId = orderId,
            status = OrderStatus.RECEIVED,
            note = "Sipariş oluşturuldu. İKRA GRAFİK REKLAM ekibimiz kısa sürede sizinle iletişime geçecektir.",
            changedBy = "Müşteri",
            createdAt = System.currentTimeMillis()
        )

        // Save locally
        db.orderDao().insertOrder(order)
        db.orderDao().insertOrderItems(listOf(orderItem))
        if (mappedFiles.isNotEmpty()) {
            db.orderDao().insertOrderFiles(mappedFiles)
        }
        db.orderDao().insertStatusHistory(history)

        // Sync with Supabase asynchronously if configured
        SupabaseConfig.postOrderToSupabase(order, listOf(orderItem), mappedFiles)

        order
    }

    suspend fun getFullOrderDetailsByCode(orderCode: String): FullOrder? = withContext(Dispatchers.IO) {
        val order = db.orderDao().getOrderByCode(orderCode.trim().uppercase()) ?: return@withContext null
        val items = db.orderDao().getItemsForOrder(order.id)
        val files = db.orderDao().getFilesForOrder(order.id)
        val history = db.orderDao().getStatusHistoryForOrder(order.id)
        FullOrder(order = order, items = items, files = files, history = history)
    }

    suspend fun getFullOrderDetailsById(orderId: String): FullOrder? = withContext(Dispatchers.IO) {
        val order = db.orderDao().getOrderById(orderId) ?: return@withContext null
        val items = db.orderDao().getItemsForOrder(order.id)
        val files = db.orderDao().getFilesForOrder(order.id)
        val history = db.orderDao().getStatusHistoryForOrder(order.id)
        FullOrder(order = order, items = items, files = files, history = history)
    }

    fun getOrdersForUser(userId: String): Flow<List<Order>> {
        return db.orderDao().getOrdersForUser(userId)
    }

    fun getFullOrdersForUser(userId: String): Flow<List<FullOrder>> {
        return db.orderDao().getOrdersForUser(userId).map { orders ->
            orders.map { order ->
                val items = db.orderDao().getItemsForOrder(order.id)
                val files = db.orderDao().getFilesForOrder(order.id)
                val history = db.orderDao().getStatusHistoryForOrder(order.id)
                FullOrder(order = order, items = items, files = files, history = history)
            }
        }
    }

    suspend fun updateOrderAdminDetails(
        orderId: String,
        newStatus: OrderStatus,
        paymentStatus: String,
        estimatedDeliveryDate: String,
        adminNote: String = "",
        changedBy: String = "İKRA Admin"
    ) = withContext(Dispatchers.IO) {
        db.orderDao().updateOrderAdminDetails(
            orderId = orderId,
            status = newStatus,
            paymentStatus = paymentStatus,
            estimatedDeliveryDate = estimatedDeliveryDate,
            adminNotes = adminNote
        )
        val noteText = adminNote.ifBlank { "Sipariş durumu ${newStatus.label} ($paymentStatus) olarak güncellendi." }
        val history = OrderStatusHistory(
            id = "hist_" + UUID.randomUUID().toString().take(12),
            orderId = orderId,
            status = newStatus,
            note = noteText,
            changedBy = changedBy,
            createdAt = System.currentTimeMillis()
        )
        db.orderDao().insertStatusHistory(history)

        // Sync with Supabase
        SupabaseConfig.updateOrderAdminDetails(
            orderId = orderId,
            newStatus = newStatus,
            paymentStatus = paymentStatus,
            estimatedDeliveryDate = estimatedDeliveryDate,
            adminNotes = adminNote,
            note = noteText,
            changedBy = changedBy
        )
    }

    suspend fun updateOrderStatus(
        orderId: String,
        newStatus: OrderStatus,
        adminNote: String = "",
        changedBy: String = "İKRA Admin"
    ) = withContext(Dispatchers.IO) {
        db.orderDao().updateOrderStatus(orderId, newStatus)
        val noteText = adminNote.ifBlank { "Sipariş durumu ${newStatus.label} olarak güncellendi." }
        val history = OrderStatusHistory(
            id = "hist_" + UUID.randomUUID().toString().take(12),
            orderId = orderId,
            status = newStatus,
            note = noteText,
            changedBy = changedBy,
            createdAt = System.currentTimeMillis()
        )
        db.orderDao().insertStatusHistory(history)

        // Sync with Supabase
        SupabaseConfig.updateOrderStatus(orderId, newStatus, noteText, changedBy)
    }

    // Admin Category & Service Operations
    suspend fun saveCategory(category: ServiceCategory) = withContext(Dispatchers.IO) {
        db.categoryDao().insertCategory(category)
    }

    suspend fun deleteCategory(category: ServiceCategory) = withContext(Dispatchers.IO) {
        db.categoryDao().deleteCategory(category)
    }

    suspend fun saveService(service: ServiceItem) = withContext(Dispatchers.IO) {
        db.serviceDao().insertService(service)
    }

    suspend fun deleteService(service: ServiceItem) = withContext(Dispatchers.IO) {
        db.serviceDao().deleteService(service)
    }

    suspend fun saveServiceField(field: ServiceField) = withContext(Dispatchers.IO) {
        db.serviceDao().insertServiceField(field)
    }

    suspend fun deleteServiceField(field: ServiceField) = withContext(Dispatchers.IO) {
        db.serviceDao().deleteServiceField(field)
    }

    // Customer Profile
    suspend fun saveProfile(profile: Profile) = withContext(Dispatchers.IO) {
        db.profileDao().insertProfile(profile)
    }

    suspend fun getProfile(userId: String): Profile? = withContext(Dispatchers.IO) {
        db.profileDao().getProfileById(userId)
    }

    fun getAllProfiles(): Flow<List<Profile>> {
        return db.profileDao().getAllProfiles()
    }

    companion object {
        @Volatile
        private var INSTANCE: IkraRepository? = null

        fun getInstance(context: Context): IkraRepository {
            return INSTANCE ?: synchronized(this) {
                val db = AppDatabase.getInstance(context)
                val instance = IkraRepository(db, context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}
