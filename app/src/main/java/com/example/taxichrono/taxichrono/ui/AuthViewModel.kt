package com.example.taxichrono.taxichrono.ui
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.taxichrono.taxichrono.model.Driver
import com.example.taxichrono.taxichrono.repository.DriverRepository
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DriverRepository(application)

    private val _authState = MutableLiveData<AuthState>()
    val authState: LiveData<AuthState> = _authState

    private val _currentDriver = MutableLiveData<Driver?>()
    val currentDriver: LiveData<Driver?> = _currentDriver

    sealed class AuthState {
        object Idle : AuthState()
        object Loading : AuthState()
        data class Success(val driver: Driver) : AuthState()
        data class Error(val message: String) : AuthState()
    }

    init {
        _currentDriver.value = repository.getCurrentDriver()
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading

            if (email.isBlank() || password.isBlank()) {
                _authState.value = AuthState.Error("Email et mot de passe requis")
                return@launch
            }

            val result = repository.login(email, password)
            result.onSuccess { driver ->
                _currentDriver.value = driver
                _authState.value = AuthState.Success(driver)
            }.onFailure { exception ->
                _authState.value = AuthState.Error(exception.message ?: "Erreur de connexion")
            }
        }
    }

    fun register(
        firstName: String,
        lastName: String,
        taxiNumber: String,
        email: String,
        password: String,
        confirmPassword: String
    ) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading

            // Validation
            when {
                firstName.isBlank() || lastName.isBlank() || taxiNumber.isBlank() ||
                        email.isBlank() || password.isBlank() || confirmPassword.isBlank() -> {
                    _authState.value = AuthState.Error("Tous les champs sont obligatoires")
                    return@launch
                }
                password != confirmPassword -> {
                    _authState.value = AuthState.Error("Les mots de passe ne correspondent pas")
                    return@launch
                }
                password.length < 6 -> {
                    _authState.value = AuthState.Error("Le mot de passe doit contenir au moins 6 caractères")
                    return@launch
                }
            }

            val result = repository.register(firstName, lastName, taxiNumber, email, password)
            result.onSuccess { driver ->
                _currentDriver.value = driver
                _authState.value = AuthState.Success(driver)
            }.onFailure { exception ->
                _authState.value = AuthState.Error(exception.message ?: "Erreur d'inscription")
            }
        }
    }

    fun logout() {
        repository.logout()
        _currentDriver.value = null
        _authState.value = AuthState.Idle
    }

    fun isLoggedIn(): Boolean {
        return repository.isLoggedIn()
    }
}