package com.example.data.local

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM service_categories WHERE isActive = 1 ORDER BY sortOrder ASC")
    fun getAllActiveCategories(): Flow<List<ServiceCategory>>

    @Query("SELECT * FROM service_categories ORDER BY sortOrder ASC")
    fun getAllCategories(): Flow<List<ServiceCategory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: ServiceCategory)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<ServiceCategory>)

    @Delete
    suspend fun deleteCategory(category: ServiceCategory)
}

@Dao
interface ServiceDao {
    @Query("SELECT * FROM services WHERE categoryId = :categoryId AND isActive = 1 ORDER BY sortOrder ASC")
    fun getServicesForCategory(categoryId: String): Flow<List<ServiceItem>>

    @Query("SELECT * FROM services WHERE isActive = 1 ORDER BY sortOrder ASC")
    fun getAllActiveServices(): Flow<List<ServiceItem>>

    @Query("SELECT * FROM services ORDER BY sortOrder ASC")
    fun getAllServices(): Flow<List<ServiceItem>>

    @Query("SELECT * FROM services WHERE id = :serviceId LIMIT 1")
    suspend fun getServiceById(serviceId: String): ServiceItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: ServiceItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServices(services: List<ServiceItem>)

    @Delete
    suspend fun deleteService(service: ServiceItem)

    @Query("SELECT * FROM service_fields WHERE serviceId = :serviceId AND isActive = 1 ORDER BY sortOrder ASC")
    fun getFieldsForService(serviceId: String): Flow<List<ServiceField>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServiceField(field: ServiceField)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServiceFields(fields: List<ServiceField>)

    @Delete
    suspend fun deleteServiceField(field: ServiceField)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun getAllOrders(): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE userId = :userId ORDER BY createdAt DESC")
    fun getOrdersForUser(userId: String): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE orderCode = :orderCode LIMIT 1")
    suspend fun getOrderByCode(orderCode: String): Order?

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrderById(orderId: String): Order?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Order)

    @Query("UPDATE orders SET status = :status, updatedAt = :updatedAt WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: String, status: OrderStatus, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE orders SET status = :status, paymentStatus = :paymentStatus, estimatedDeliveryDate = :estimatedDeliveryDate, adminNotes = :adminNotes, updatedAt = :updatedAt WHERE id = :orderId")
    suspend fun updateOrderAdminDetails(orderId: String, status: OrderStatus, paymentStatus: String, estimatedDeliveryDate: String, adminNotes: String, updatedAt: Long = System.currentTimeMillis())

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(items: List<OrderItem>)

    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    suspend fun getItemsForOrder(orderId: String): List<OrderItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderFiles(files: List<OrderFile>)

    @Query("SELECT * FROM order_files WHERE orderId = :orderId")
    suspend fun getFilesForOrder(orderId: String): List<OrderFile>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatusHistory(history: OrderStatusHistory)

    @Query("SELECT * FROM order_status_history WHERE orderId = :orderId ORDER BY createdAt ASC")
    suspend fun getStatusHistoryForOrder(orderId: String): List<OrderStatusHistory>
}

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles WHERE id = :userId LIMIT 1")
    suspend fun getProfileById(userId: String): Profile?

    @Query("SELECT * FROM profiles ORDER BY createdAt DESC")
    fun getAllProfiles(): Flow<List<Profile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: Profile)
}
