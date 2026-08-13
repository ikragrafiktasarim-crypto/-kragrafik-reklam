package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// User Profile Role
enum class UserRole {
    CUSTOMER, ADMIN
}

// Supabase & Room Model: Profile
@Entity(tableName = "profiles")
data class Profile(
    @PrimaryKey val id: String,
    val fullName: String,
    val phone: String,
    val email: String,
    val companyName: String = "",
    val address: String = "",
    val role: UserRole = UserRole.CUSTOMER,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// Service Categories
@Entity(tableName = "service_categories")
data class ServiceCategory(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val imageUrl: String = "",
    val iconName: String = "ic_default",
    val isActive: Boolean = true,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

// Services / Products
@Entity(tableName = "services")
data class ServiceItem(
    @PrimaryKey val id: String,
    val categoryId: String,
    val name: String,
    val description: String,
    val imageUrl: String = "",
    val isActive: Boolean = true,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// Dynamic Form Field Types
enum class FieldType {
    TEXT, NUMBER, SELECT, RADIO, CHECKBOX, DIMENSION_EN_BOY
}

// Service Field Configuration for Dynamic Form
@Entity(tableName = "service_fields")
data class ServiceField(
    @PrimaryKey val id: String,
    val serviceId: String,
    val label: String,
    val fieldType: FieldType,
    val unit: String = "", // e.g. "cm", "mm", "adet"
    val isRequired: Boolean = true,
    val isActive: Boolean = true,
    val sortOrder: Int = 0,
    val helpText: String = "",
    val optionsJson: String = "[]", // Stores JSON list of option strings e.g. ["Tek Yön", "Çift Yön"]
    val createdAt: Long = System.currentTimeMillis()
)

// Service Field Option
@Entity(tableName = "service_field_options")
data class ServiceFieldOption(
    @PrimaryKey val id: String,
    val fieldId: String,
    val optionLabel: String,
    val optionValue: String,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

// Order Status Enum
enum class OrderStatus(val label: String, val stepIndex: Int) {
    RECEIVED("Sipariş Alındı", 1),
    DESIGNING("Tasarım Hazırlanıyor", 2),
    PENDING_APPROVAL("Müşteri Onayı Bekliyor", 3),
    IN_PRODUCTION("Üretime Alındı", 4),
    READY("Hazır", 5),
    DELIVERED("Teslim Edildi", 6),
    QUOTING("Teklif Hazırlanıyor", 1),
    PRINTING("Baskıda", 4),
    CANCELLED("İptal Edildi", 0);

    companion object {
        fun fromLabel(label: String): OrderStatus {
            return entries.find { it.label.equals(label, ignoreCase = true) } ?: RECEIVED
        }

        // Canonical 6 steps requested for Customer Order Tracking
        val TRACKING_STEPS = listOf(
            RECEIVED,
            DESIGNING,
            PENDING_APPROVAL,
            IN_PRODUCTION,
            READY,
            DELIVERED
        )
    }
}

// Order Entity
@Entity(tableName = "orders")
data class Order(
    @PrimaryKey val id: String,
    val orderCode: String, // e.g. IKR-2026-0001
    val userId: String = "",
    val customerName: String,
    val customerPhone: String,
    val customerEmail: String = "",
    val companyName: String = "",
    val address: String = "",
    val status: OrderStatus = OrderStatus.RECEIVED,
    val customerNotes: String = "",
    val adminNotes: String = "",
    val totalPrice: Double = 0.0,
    val estimatedDeliveryDate: String = "", // e.g. "15 Ağustos 2026"
    val paymentStatus: String = "Ödeme Bekliyor", // e.g. "Ödendi", "Ödeme Bekliyor"
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun getFormattedDeliveryDate(): String {
        if (estimatedDeliveryDate.isNotBlank()) return estimatedDeliveryDate
        val deliveryTimeMs = createdAt + (3 * 24 * 3600 * 1000L)
        val sdf = java.text.SimpleDateFormat("dd MMMM yyyy", java.util.Locale("tr"))
        return sdf.format(java.util.Date(deliveryTimeMs))
    }

    fun getFormattedPaymentStatus(): String {
        if (paymentStatus.isNotBlank()) return paymentStatus
        return if (totalPrice > 0) "Ödeme Bekliyor" else "Teklif Aşaması"
    }
}

// Order Item
@Entity(tableName = "order_items")
data class OrderItem(
    @PrimaryKey val id: String,
    val orderId: String,
    val serviceId: String,
    val serviceName: String,
    val categoryName: String = "",
    val quantity: Int = 1,
    val dimensionsText: String = "", // e.g. "En: 100cm, Boy: 200cm"
    val configurationsJson: String = "{}", // Key-value map of field responses
    val itemNotes: String = ""
)

// Attached File in Order
@Entity(tableName = "order_files")
data class OrderFile(
    @PrimaryKey val id: String,
    val orderId: String,
    val fileName: String,
    val fileUri: String = "",
    val fileType: String = "pdf",
    val fileSizeText: String = "1.2 MB",
    val uploadedAt: Long = System.currentTimeMillis()
)

// Order Status History Entry
@Entity(tableName = "order_status_history")
data class OrderStatusHistory(
    @PrimaryKey val id: String,
    val orderId: String,
    val status: OrderStatus,
    val note: String = "",
    val changedBy: String = "Sistem",
    val createdAt: Long = System.currentTimeMillis()
)

// Aggregate Order with Items & Files for UI
data class FullOrder(
    val order: Order,
    val items: List<OrderItem> = emptyList(),
    val files: List<OrderFile> = emptyList(),
    val history: List<OrderStatusHistory> = emptyList()
)
