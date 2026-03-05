package com.save.statussaver2026.vmFactory

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.save.statussaver2026.data.StatusRepository
import com.save.statussaver2026.viewmodel.HomeViewModel

class HomeViewModelFactory(
    private val application: Application,
    private val repository: StatusRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            // Pass both application and repository here
            return HomeViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}