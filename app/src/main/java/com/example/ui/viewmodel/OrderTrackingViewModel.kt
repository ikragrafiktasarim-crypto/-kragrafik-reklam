package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.FullOrder
import com.example.data.repository.IkraRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface OrderTrackingState {
    data object Idle : OrderTrackingState
    data object Loading : OrderTrackingState
    data class Found(val fullOrder: FullOrder) : OrderTrackingState
    data class NotFound(val searchedCode: String) : OrderTrackingState
    data class Error(val message: String) : OrderTrackingState
}

class OrderTrackingViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = IkraRepository.getInstance(application)

    val searchCode = MutableStateFlow("")

    private val _trackingState = MutableStateFlow<OrderTrackingState>(OrderTrackingState.Idle)
    val trackingState: StateFlow<OrderTrackingState> = _trackingState

    fun searchOrder(code: String? = null) {
        val targetCode = (code ?: searchCode.value).trim().uppercase()
        if (targetCode.isBlank()) {
            _trackingState.value = OrderTrackingState.Error("Lütfen geçerli bir sipariş kodu giriniz (Örn: IKR-2026-0001)")
            return
        }

        viewModelScope.launch {
            _trackingState.value = OrderTrackingState.Loading
            val fullOrder = repository.getFullOrderDetailsByCode(targetCode)
            if (fullOrder != null) {
                _trackingState.value = OrderTrackingState.Found(fullOrder)
            } else {
                _trackingState.value = OrderTrackingState.NotFound(targetCode)
            }
        }
    }

    fun loadOrderById(orderId: String) {
        viewModelScope.launch {
            _trackingState.value = OrderTrackingState.Loading
            val fullOrder = repository.getFullOrderDetailsById(orderId)
            if (fullOrder != null) {
                _trackingState.value = OrderTrackingState.Found(fullOrder)
            } else {
                _trackingState.value = OrderTrackingState.Error("Sipariş bulunamadı.")
            }
        }
    }

    fun clearSearch() {
        searchCode.value = ""
        _trackingState.value = OrderTrackingState.Idle
    }
}
