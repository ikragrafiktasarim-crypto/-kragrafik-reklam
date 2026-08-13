package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Order
import com.example.data.model.OrderFile
import com.example.data.model.ServiceField
import com.example.data.model.ServiceItem
import com.example.data.repository.IkraRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface OrderSubmissionState {
    data object Idle : OrderSubmissionState
    data object Submitting : OrderSubmissionState
    data class Success(val order: Order) : OrderSubmissionState
    data class Error(val message: String) : OrderSubmissionState
}

class ServiceFormViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = IkraRepository.getInstance(application)

    private val _selectedService = MutableStateFlow<ServiceItem?>(null)
    val selectedService: StateFlow<ServiceItem?> = _selectedService

    private val _categoryName = MutableStateFlow("")
    val categoryName: StateFlow<String> = _categoryName

    val serviceFields: StateFlow<List<ServiceField>> = _selectedService
        .flatMapLatest { service ->
            if (service == null) flowOf(emptyList())
            else repository.getFieldsForService(service.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dynamic Form Values State (Field Label -> Selected/Entered Value)
    private val _formValues = MutableStateFlow<Map<String, String>>(emptyMap())
    val formValues: StateFlow<Map<String, String>> = _formValues

    // Customer Form Data
    val customerName = MutableStateFlow("")
    val customerPhone = MutableStateFlow("")
    val customerEmail = MutableStateFlow("")
    val companyName = MutableStateFlow("")
    val address = MutableStateFlow("")
    val customerNotes = MutableStateFlow("")
    val quantity = MutableStateFlow("1")

    // Dimensions state for En / Boy if needed
    val widthCm = MutableStateFlow("")
    val heightCm = MutableStateFlow("")

    // Uploaded design files list
    private val _uploadedFiles = MutableStateFlow<List<OrderFile>>(emptyMap<String, String>().let { emptyList() })
    val uploadedFiles: StateFlow<List<OrderFile>> = _uploadedFiles

    private val _submissionState = MutableStateFlow<OrderSubmissionState>(OrderSubmissionState.Idle)
    val submissionState: StateFlow<OrderSubmissionState> = _submissionState

    fun initService(serviceId: String, categoryName: String = "") {
        _categoryName.value = categoryName
        viewModelScope.launch {
            val service = repository.getServiceById(serviceId)
            _selectedService.value = service
            _formValues.value = emptyMap()
            _uploadedFiles.value = emptyList()
            _submissionState.value = OrderSubmissionState.Idle

            val activeUserId = repository.getActiveUserId()
            if (!activeUserId.isNullOrBlank()) {
                val profile = repository.getProfile(activeUserId)
                if (profile != null) {
                    if (customerName.value.isBlank()) customerName.value = profile.fullName
                    if (customerPhone.value.isBlank()) customerPhone.value = profile.phone
                    if (customerEmail.value.isBlank()) customerEmail.value = profile.email
                    if (companyName.value.isBlank()) companyName.value = profile.companyName
                    if (address.value.isBlank()) address.value = profile.address
                }
            }
        }
    }

    fun updateFormField(fieldLabel: String, value: String) {
        val current = _formValues.value.toMutableMap()
        current[fieldLabel] = value
        _formValues.value = current
    }

    fun addUploadedFile(fileName: String, uri: Uri?, fileType: String = "pdf", fileSize: String = "2.4 MB") {
        val file = OrderFile(
            id = "temp_" + System.currentTimeMillis(),
            orderId = "",
            fileName = fileName,
            fileUri = uri?.toString() ?: "",
            fileType = fileType,
            fileSizeText = fileSize
        )
        _uploadedFiles.value = _uploadedFiles.value + file
    }

    fun removeUploadedFile(file: OrderFile) {
        _uploadedFiles.value = _uploadedFiles.value - file
    }

    fun submitOrder() {
        val service = selectedService.value ?: return
        if (customerName.value.isBlank()) {
            _submissionState.value = OrderSubmissionState.Error("Lütfen Ad Soyad alanını doldurunuz.")
            return
        }
        if (customerPhone.value.isBlank()) {
            _submissionState.value = OrderSubmissionState.Error("Lütfen İletişim Telefonu giriniz.")
            return
        }

        viewModelScope.launch {
            _submissionState.value = OrderSubmissionState.Submitting
            try {
                val qty = quantity.value.toIntOrNull() ?: 1
                val dimText = buildString {
                    if (widthCm.value.isNotBlank()) append("En: ${widthCm.value} cm")
                    if (heightCm.value.isNotBlank()) {
                        if (isNotEmpty()) append(", ")
                        append("Boy: ${heightCm.value} cm")
                    }
                }

                val activeUserId = repository.getActiveUserId() ?: ""

                val order = repository.createOrder(
                    customerName = customerName.value.trim(),
                    customerPhone = customerPhone.value.trim(),
                    customerEmail = customerEmail.value.trim(),
                    companyName = companyName.value.trim(),
                    address = address.value.trim(),
                    customerNotes = customerNotes.value.trim(),
                    serviceItem = service,
                    categoryName = categoryName.value,
                    quantity = qty,
                    dimensionsText = dimText,
                    configurationsMap = formValues.value,
                    fileAttachments = uploadedFiles.value,
                    userId = activeUserId
                )

                _submissionState.value = OrderSubmissionState.Success(order)
            } catch (e: Exception) {
                _submissionState.value = OrderSubmissionState.Error(e.message ?: "Sipariş oluşturulurken bir hata oluştu.")
            }
        }
    }

    fun resetSubmissionState() {
        _submissionState.value = OrderSubmissionState.Idle
    }
}
