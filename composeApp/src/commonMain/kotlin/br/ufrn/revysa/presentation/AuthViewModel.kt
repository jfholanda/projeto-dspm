package br.ufrn.revysa.presentation

import androidx.lifecycle.ViewModel
import br.ufrn.revysa.AuthErrors
import br.ufrn.revysa.authErrors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal data class AuthFormState(
    val register: Boolean,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val attempted: Boolean = false,
    val errors: AuthErrors = AuthErrors(null, null, null),
)

internal class AuthViewModel : ViewModel() {
    private val mutableState = MutableStateFlow(AuthFormState(register = false))
    val state = mutableState.asStateFlow()

    fun setMode(register: Boolean) {
        mutableState.value = AuthFormState(register = register)
    }

    fun onNameChanged(name: String) {
        mutableState.update { it.copy(name = name) }
    }

    fun onEmailChanged(email: String) {
        mutableState.update { it.copy(email = email) }
    }

    fun onPasswordChanged(password: String) {
        mutableState.update { it.copy(password = password) }
    }

    fun submitDemo(): Boolean {
        val current = mutableState.value
        val errors = authErrors(current.register, current.name, current.email, current.password)
        mutableState.value = current.copy(attempted = true, errors = errors)
        if (!errors.valid) return false
        mutableState.update { it.copy(password = "") }
        return true
    }
}
