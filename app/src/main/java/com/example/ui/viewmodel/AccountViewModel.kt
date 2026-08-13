package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.FullOrder
import com.example.data.model.Order
import com.example.data.model.Profile
import com.example.data.model.UserRole
import com.example.data.repository.IkraRepository
import com.example.data.repository.SupabaseConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AccountViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = IkraRepository.getInstance(application)

    private val _currentProfile = MutableStateFlow<Profile?>(null)
    val currentProfile: StateFlow<Profile?> = _currentProfile

    val selectedAuthTab = MutableStateFlow(0) // 0: Login, 1: Sign Up

    val userOrders: StateFlow<List<Order>> = _currentProfile
        .flatMapLatest { profile ->
            if (profile == null) flowOf(emptyList())
            else repository.getOrdersForUser(profile.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userFullOrders: StateFlow<List<FullOrder>> = _currentProfile
        .flatMapLatest { profile ->
            if (profile == null) flowOf(emptyList())
            else repository.getFullOrdersForUser(profile.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fullName = MutableStateFlow("")
    val phone = MutableStateFlow("")
    val email = MutableStateFlow("")
    val password = MutableStateFlow("")
    val companyName = MutableStateFlow("")
    val address = MutableStateFlow("")

    private val _profileSavedMessage = MutableStateFlow("")
    val profileSavedMessage: StateFlow<String> = _profileSavedMessage

    private val _authErrorMessage = MutableStateFlow("")
    val authErrorMessage: StateFlow<String> = _authErrorMessage

    init {
        val activeId = repository.getActiveUserId()
        if (!activeId.isNullOrBlank()) {
            viewModelScope.launch {
                val localProfile = repository.getProfile(activeId)
                if (localProfile != null) {
                    setProfileState(localProfile)
                } else {
                    val remoteProfile = SupabaseConfig.fetchProfile(activeId)
                    if (remoteProfile != null) {
                        repository.saveProfile(remoteProfile)
                        setProfileState(remoteProfile)
                    } else {
                        repository.setActiveUserId(null)
                    }
                }
            }
        }
    }

    private fun setProfileState(profile: Profile) {
        _currentProfile.value = profile
        fullName.value = profile.fullName
        phone.value = profile.phone
        email.value = profile.email
        companyName.value = profile.companyName
        address.value = profile.address
    }

    fun saveProfileInfo() {
        val current = _currentProfile.value ?: return

        val updated = current.copy(
            fullName = fullName.value.ifBlank { "Müşteri" },
            phone = phone.value,
            email = email.value,
            companyName = companyName.value,
            address = address.value,
            updatedAt = System.currentTimeMillis()
        )

        viewModelScope.launch {
            repository.saveProfile(updated)
            SupabaseConfig.upsertProfile(updated)
            _currentProfile.value = updated
            _profileSavedMessage.value = "Profil bilgileriniz başarıyla güncellendi."
        }
    }

    fun signUpWithSupabase(onSuccess: () -> Unit = {}) {
        if (email.value.isBlank() || password.value.isBlank()) {
            _authErrorMessage.value = "Lütfen e-posta ve şifre giriniz."
            return
        }
        if (fullName.value.isBlank()) {
            _authErrorMessage.value = "Lütfen Ad Soyad giriniz."
            return
        }

        viewModelScope.launch {
            _authErrorMessage.value = ""
            val result = SupabaseConfig.signUp(
                email = email.value.trim(),
                pass = password.value.trim(),
                fullName = fullName.value.trim(),
                phone = phone.value.trim(),
                companyName = companyName.value.trim(),
                address = address.value.trim()
            )

            result.fold(
                onSuccess = { profile ->
                    repository.saveProfile(profile)
                    repository.setActiveUserId(profile.id)
                    setProfileState(profile)
                    _profileSavedMessage.value = "Hesabınız başarıyla oluşturuldu."
                    _authErrorMessage.value = ""
                    onSuccess()
                },
                onFailure = { error ->
                    _authErrorMessage.value = error.message ?: "Kayıt sırasında bir hata oluştu."
                }
            )
        }
    }

    fun signInWithSupabase(onSuccess: () -> Unit = {}) {
        if (email.value.isBlank() || password.value.isBlank()) {
            _authErrorMessage.value = "Lütfen e-posta ve şifre giriniz."
            return
        }

        viewModelScope.launch {
            _authErrorMessage.value = ""
            val result = SupabaseConfig.signIn(
                email = email.value.trim(),
                pass = password.value.trim()
            )

            result.fold(
                onSuccess = { profile ->
                    repository.saveProfile(profile)
                    repository.setActiveUserId(profile.id)
                    setProfileState(profile)
                    _profileSavedMessage.value = "Başarıyla giriş yapıldı."
                    _authErrorMessage.value = ""
                    onSuccess()
                },
                onFailure = { error ->
                    _authErrorMessage.value = error.message ?: "Giriş yapılamadı. Bilgilerinizi kontrol ediniz."
                }
            )
        }
    }

    fun signOut() {
        repository.setActiveUserId(null)
        SupabaseConfig.signOut()
        _currentProfile.value = null
        email.value = ""
        password.value = ""
        fullName.value = ""
        phone.value = ""
        companyName.value = ""
        address.value = ""
        _profileSavedMessage.value = "Oturum kapatıldı."
        _authErrorMessage.value = ""
    }

    fun clearSavedMessage() {
        _profileSavedMessage.value = ""
        _authErrorMessage.value = ""
    }
}
