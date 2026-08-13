package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.IkraRepository
import com.example.data.repository.SupabaseConfig
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class AdminViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = IkraRepository.getInstance(application)

    val allOrders: StateFlow<List<Order>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCategories: StateFlow<List<ServiceCategory>> = repository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allServices: StateFlow<List<ServiceItem>> = repository.allServices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProfiles: StateFlow<List<Profile>> = repository.getAllProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Admin Auth/PIN State
    val isAdminAuthenticated = MutableStateFlow(false)
    val adminPinInput = MutableStateFlow("")
    val adminAuthError = MutableStateFlow("")

    // Supabase Settings State
    val supabaseUrlInput = MutableStateFlow(SupabaseConfig.supabaseUrl)
    val supabaseKeyInput = MutableStateFlow(SupabaseConfig.supabaseKey)
    val supabaseSaveMessage = MutableStateFlow("")

    // Selected order for status editing & management
    private val _selectedOrderDetails = MutableStateFlow<FullOrder?>(null)
    val selectedOrderDetails: StateFlow<FullOrder?> = _selectedOrderDetails

    // Order Management Editing Form State
    val newStatusSelection = MutableStateFlow(OrderStatus.RECEIVED)
    val editingPaymentStatus = MutableStateFlow("Ödeme Bekliyor")
    val editingDeliveryDate = MutableStateFlow("")
    val editingAdminNotes = MutableStateFlow("")
    val statusUpdateNote = MutableStateFlow("")

    // Search & Filter State for Orders List
    val searchQuery = MutableStateFlow("")
    val selectedStatusFilter = MutableStateFlow<OrderStatus?>(null)

    fun authenticateAdmin(pin: String): Boolean {
        if (pin == "1234" || pin == "2026") {
            isAdminAuthenticated.value = true
            adminAuthError.value = ""
            return true
        } else {
            adminAuthError.value = "Hatalı Yönetici PIN Kodu! (Varsayılan PIN: 1234)"
            return false
        }
    }

    fun logoutAdmin() {
        isAdminAuthenticated.value = false
        adminPinInput.value = ""
    }

    fun selectOrderForStatusEdit(orderId: String) {
        viewModelScope.launch {
            val full = repository.getFullOrderDetailsById(orderId)
            _selectedOrderDetails.value = full
            if (full != null) {
                newStatusSelection.value = full.order.status
                editingPaymentStatus.value = full.order.getFormattedPaymentStatus()
                editingDeliveryDate.value = full.order.getFormattedDeliveryDate()
                editingAdminNotes.value = full.order.adminNotes
                statusUpdateNote.value = ""
            }
        }
    }

    fun updateOrderAdminDetails() {
        val details = selectedOrderDetails.value ?: return
        viewModelScope.launch {
            repository.updateOrderAdminDetails(
                orderId = details.order.id,
                newStatus = newStatusSelection.value,
                paymentStatus = editingPaymentStatus.value,
                estimatedDeliveryDate = editingDeliveryDate.value,
                adminNote = editingAdminNotes.value
            )
            // Refresh detail
            _selectedOrderDetails.value = repository.getFullOrderDetailsById(details.order.id)
        }
    }

    fun updateOrderStatus() {
        val details = selectedOrderDetails.value ?: return
        viewModelScope.launch {
            repository.updateOrderStatus(
                orderId = details.order.id,
                newStatus = newStatusSelection.value,
                adminNote = statusUpdateNote.value
            )
            // Refresh detail
            _selectedOrderDetails.value = repository.getFullOrderDetailsById(details.order.id)
        }
    }

    fun addCategory(name: String, description: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val newCat = ServiceCategory(
                id = "cat_" + UUID.randomUUID().toString().take(8),
                name = name,
                description = description,
                sortOrder = (allCategories.value.maxOfOrNull { it.sortOrder } ?: 0) + 1
            )
            repository.saveCategory(newCat)
        }
    }

    fun addService(categoryId: String, name: String, description: String) {
        if (name.isBlank() || categoryId.isBlank()) return
        viewModelScope.launch {
            val newService = ServiceItem(
                id = "srv_" + UUID.randomUUID().toString().take(8),
                categoryId = categoryId,
                name = name,
                description = description,
                sortOrder = (allServices.value.maxOfOrNull { it.sortOrder } ?: 0) + 1
            )
            repository.saveService(newService)
        }
    }

    fun addServiceField(
        serviceId: String,
        label: String,
        fieldType: FieldType,
        unit: String,
        optionsText: String
    ) {
        if (label.isBlank() || serviceId.isBlank()) return
        viewModelScope.launch {
            val optionsList = optionsText.split(",").map { it.trim() }.filter { it.isNotBlank() }
            val optionsJson = optionsList.joinToString(prefix = "[", postfix = "]", separator = ",") { "\"$it\"" }
            val newField = ServiceField(
                id = "fld_" + UUID.randomUUID().toString().take(8),
                serviceId = serviceId,
                label = label,
                fieldType = fieldType,
                unit = unit,
                optionsJson = optionsJson
            )
            repository.saveServiceField(newField)
        }
    }

    fun saveSupabaseSettings() {
        SupabaseConfig.supabaseUrl = supabaseUrlInput.value.trim()
        SupabaseConfig.supabaseKey = supabaseKeyInput.value.trim()
        supabaseSaveMessage.value = "Supabase bağlantı bilgileri kaydedildi."
    }
}
