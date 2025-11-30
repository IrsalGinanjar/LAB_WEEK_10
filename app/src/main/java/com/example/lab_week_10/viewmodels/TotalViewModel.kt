package com.example.lab_week_10.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class TotalViewModel : ViewModel() {
    private val _totalValue = MutableLiveData<Int>()
    val totalValue: LiveData<Int> = _totalValue

    private val _lastUpdated = MutableLiveData<String>()
    val lastUpdated: LiveData<String> = _lastUpdated

    fun setTotal(newTotal: Int) {
        _totalValue.value = newTotal
    }

    fun setLastUpdated(date: String) {
        _lastUpdated.value = date
    }

    fun incrementTotal() {
        val current = _totalValue.value ?: 0
        _totalValue.value = current + 1
    }

    fun getCurrentTotal(): Int {
        return _totalValue.value ?: 0
    }
}