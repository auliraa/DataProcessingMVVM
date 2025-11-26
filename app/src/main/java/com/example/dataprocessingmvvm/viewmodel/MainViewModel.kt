package com.example.dataprocessingmvvm.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dataprocessingmvvm.model.DataItem
import com.example.dataprocessingmvvm.repository.DataRepository
import kotlinx.coroutines.launch

class MainViewModel(private val repo: DataRepository) : ViewModel() {

    val dataList = MutableLiveData<List<DataItem>>()   // hasil data JSON
    val isLoading = MutableLiveData<Boolean>()         // status loading

    fun loadData() {
        isLoading.value = true

        viewModelScope.launch {
            val data = repo.loadData()
            dataList.value = data
            isLoading.value = false
        }
    }
}