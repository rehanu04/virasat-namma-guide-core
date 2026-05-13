package com.masterrlabs.virasatnamma.ui.screens.login

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    application: Application
) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("virasat_auth", Context.MODE_PRIVATE)

    fun saveUser(name: String, email: String) {
        prefs.edit().apply {
            putString("user_name", name)
            putString("user_email", email)
            apply()
        }
    }

    fun getUserName(): String {
        return prefs.getString("user_name", "Explorer") ?: "Explorer"
    }

    fun getUserEmail(): String {
        return prefs.getString("user_email", "") ?: ""
    }
}
