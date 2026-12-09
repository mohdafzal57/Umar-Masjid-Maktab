package com.example.umarmasjid.feature.payments.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.umarmasjid.core.domain.repository.PaymentRepository
import com.example.umarmasjid.core.domain.repository.StudentRepository
import com.example.umarmasjid.core.common.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentsViewModel @Inject constructor(
    private val offlineFirstStudentRepository: StudentRepository,
    private val offlineFirstPaymentRepository: PaymentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaymentState())
    val uiState = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")

    /*private val start = DateUtils.getStartOfMonthMillis()
    private val end = DateUtils.getEndOfMonthMillis()*/

    private val startOfTheMonth = DateUtils.getCurrentMonthRange().first
    private val startOfNextMonth = DateUtils.getCurrentMonthRange().second

    init {
        loadData()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            combine(
                offlineFirstPaymentRepository.getAllStudentsWithPaymentWithinMonth(startOfTheMonth, startOfNextMonth),
                offlineFirstStudentRepository.getStudentsWhoNotPaid(startOfTheMonth, startOfNextMonth),
                _searchQuery
            ) { paid, unpaid, query ->
                val filteredPaid = if (query.isBlank()) paid else paid.filter { 
                    it.studentName.contains(query, ignoreCase = true)
                }
                val filteredUnpaid = if (query.isBlank()) unpaid else unpaid.filter { 
                    it.name.contains(query, ignoreCase = true)
                }
                Triple(filteredPaid, filteredUnpaid, query)
            }.collect { (paidStudents, unpaidStudents, query) ->
                _uiState.update {
                    it.copy(
                        searchQuery = query,
                        paidStudents = paidStudents,
                        unpaidStudents = unpaidStudents,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun insertPayment(
        studentId: String,
        amount: Double,
        note: String?
    ) {
        viewModelScope.launch {
            offlineFirstPaymentRepository.insertPayment(studentId, amount, note)
        }
    }
}

enum class PaymentStatus(val label: String) {
    PAID("Paid"),
    UNPAID("Unpaid")
}
