package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.FieldType
import com.example.data.model.OrderStatus
import com.example.data.model.UserRole

class Converters {
    @TypeConverter
    fun fromOrderStatus(value: OrderStatus): String = value.name

    @TypeConverter
    fun toOrderStatus(value: String): OrderStatus = try {
        OrderStatus.valueOf(value)
    } catch (e: Exception) {
        OrderStatus.RECEIVED
    }

    @TypeConverter
    fun fromUserRole(value: UserRole): String = value.name

    @TypeConverter
    fun toUserRole(value: String): UserRole = try {
        UserRole.valueOf(value)
    } catch (e: Exception) {
        UserRole.CUSTOMER
    }

    @TypeConverter
    fun fromFieldType(value: FieldType): String = value.name

    @TypeConverter
    fun toFieldType(value: String): FieldType = try {
        FieldType.valueOf(value)
    } catch (e: Exception) {
        FieldType.TEXT
    }
}
