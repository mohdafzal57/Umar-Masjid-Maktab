package com.example.umarmasjid.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.umarmasjid.core.domain.repository.AuthRepository
import com.example.umarmasjid.core.domain.repository.ContactsRepository
import com.example.umarmasjid.core.domain.repository.AuthState
import com.example.umarmasjid.core.domain.repository.StudentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val offlineFirstStudentRepository: StudentRepository,
    private val authRepository: AuthRepository,
    private val contactsRepository: ContactsRepository,
    private val systemSettingsPreferences: com.example.umarmasjid.core.data.preferences.SystemSettingsPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow<SettingsUiState>(SettingsUiState.Idle)
    val uiState = _uiState.asStateFlow()

    private val _importState = MutableStateFlow<ImportUiState>(ImportUiState.Idle)
    val importState = _importState.asStateFlow()

    val darkThemeConfig = systemSettingsPreferences.settings
        .map { it.darkThemeConfig }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = com.example.umarmasjid.core.data.preferences.DarkThemeConfig.FOLLOW_SYSTEM
        )

    fun setDarkThemeConfig(config: com.example.umarmasjid.core.data.preferences.DarkThemeConfig) {
        viewModelScope.launch {
            systemSettingsPreferences.setDarkThemeConfig(config)
        }
    }

    fun logout(){
        viewModelScope.launch {
            authRepository.logout()
        }
    }

    fun exportAsCsv() {
        viewModelScope.launch {
            _uiState.value = SettingsUiState.Loading
            try {
                val students = offlineFirstStudentRepository.getAllStudents().first()
                if (students.isEmpty()) {
                    _uiState.value = SettingsUiState.Error("No student records found.")
                    return@launch
                }

                val csvHeader = "ID,Name,Phone,Enrollment Date\n"
                val dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
                val csvContent = students.joinToString("\n", prefix = csvHeader) { student ->
                    "${student.id},${student.name},${student.phoneNumber},${student.enrollmentDate.format(dateFormatter)}"
                }

                _uiState.value = SettingsUiState.Success(csvContent, "text/csv", "Students_Records.csv")
            } catch (e: Exception) {
                _uiState.value = SettingsUiState.Error("Export failed: ${e.localizedMessage}")
            }
        }
    }

    fun exportAsVcf() {
        viewModelScope.launch {
            _uiState.value = SettingsUiState.Loading
            try {
                val students = offlineFirstStudentRepository.getAllStudents().first()
                if (students.isEmpty()) {
                    _uiState.value = SettingsUiState.Error("No student records found.")
                    return@launch
                }

                val vcfContent = StringBuilder()
                students.forEach { student ->
                    vcfContent.append("BEGIN:VCARD\n")
                    vcfContent.append("VERSION:3.0\n")
                    vcfContent.append("FN:${student.name}\n")
                    vcfContent.append("TEL;TYPE=CELL:${student.phoneNumber}\n")
                    vcfContent.append("END:VCARD\n")
                }

                _uiState.value = SettingsUiState.Success(vcfContent.toString(), "text/vcard", "Students_Contacts.vcf")
            } catch (e: Exception) {
                _uiState.value = SettingsUiState.Error("Export failed: ${e.localizedMessage}")
            }
        }
    }

    fun importStudentsFromContacts() {
        viewModelScope.launch {
            _importState.value = ImportUiState.Loading
            try {
                val contacts = contactsRepository.getContacts().map { contact ->
                    ContactInfo(name = contact.name, phoneNumber = contact.phoneNumber)
                }
                _importState.value = ImportUiState.ShowContactPicker(contacts)
            } catch (exception: Exception) {
                _importState.value = ImportUiState.Error(
                    "Failed to load contacts: ${exception.localizedMessage}"
                )
            }
        }
    }

    fun addSelectedStudents(selectedContacts: List<ContactInfo>) {
        viewModelScope.launch {
            _importState.value = ImportUiState.Loading
            try {
                selectedContacts.forEach { contact ->
                    offlineFirstStudentRepository.addStudent(
                        name = contact.name,
                        phoneNumber = contact.phoneNumber,
                    )
                }
                _importState.value = ImportUiState.Success("${selectedContacts.size} students imported.")
            } catch (e: Exception) {
                _importState.value = ImportUiState.Error("Import failed: ${e.localizedMessage}")
            }
        }
    }

    fun resetState() {
        _uiState.value = SettingsUiState.Idle
    }

    fun resetImportState() {
        _importState.value = ImportUiState.Idle
    }
}

data class ContactInfo(
    val name: String,
    val phoneNumber: String,
    val isSelected: Boolean = false
)

sealed class SettingsUiState {
    object Idle : SettingsUiState()
    object Loading : SettingsUiState()
    data class Success(val data: String, val mimeType: String, val fileName: String) : SettingsUiState()
    data class Error(val message: String) : SettingsUiState()
}

sealed class ImportUiState {
    object Idle : ImportUiState()
    object Loading : ImportUiState()
    data class ShowContactPicker(val contacts: List<ContactInfo>) : ImportUiState()
    data class Success(val message: String) : ImportUiState()
    data class Error(val message: String) : ImportUiState()
}
