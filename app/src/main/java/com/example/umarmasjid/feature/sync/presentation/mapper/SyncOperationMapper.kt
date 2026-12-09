package com.example.umarmasjid.feature.sync.presentation.mapper

import com.example.umarmasjid.core.domain.model.SyncOperation
import com.example.umarmasjid.feature.sync.presentation.model.SyncOperationUiModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object SyncOperationMapper {

    private val dateFormatter = SimpleDateFormat("dd MMM HH:mm", Locale.US)
    private val detailsDateFormatter = SimpleDateFormat("dd MMM yyyy", Locale.US)

    // Using a builder to avoid deprecation warnings
    private val currencyFormat = NumberFormat.getCurrencyInstance(
        Locale.Builder().setLanguage("en").setRegion("IN").build()
    ).apply {
        maximumFractionDigits = 0
    }

    fun mapToUiModel(entity: SyncOperation): SyncOperationUiModel {
        val operationText = getOperationLabel(entity.operation)
        val entityText = getEntityLabel(entity.entityType)

        val title = entity.entityName?.uppercase() ?: entityText.uppercase()
        val dateToDisplay = entity.syncedAt ?: entity.createdAt
        val timestampText = dateFormatter.format(Date(dateToDisplay)).uppercase()

        val subtitle = buildSubtitle(operationText, entityText, entity)

        val status = when (entity.status) {
            "SYNCED" -> com.example.umarmasjid.feature.sync.presentation.model.SyncOperationStatus.SYNCED
            "FAILED" -> com.example.umarmasjid.feature.sync.presentation.model.SyncOperationStatus.FAILED
            else -> com.example.umarmasjid.feature.sync.presentation.model.SyncOperationStatus.PENDING
        }

        return SyncOperationUiModel(
            id = entity.id,
            title = title,
            subtitle = subtitle,
            status = status,
            timestampText = timestampText,
            errorMessage = entity.errorMessage
        )
    }

    private fun getOperationLabel(operation: String): String {
        return when (operation) {
            "INSERT" -> "Created"
            "UPDATE" -> "Updated"
            "DELETE" -> "Deleted"
            else -> operation.lowercase().replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString()
            }
        }
    }

    private fun getEntityLabel(entityType: String): String {
        return entityType.lowercase().replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString()
        }
    }

    private fun buildSubtitle(operationText: String, entityText: String, entity: SyncOperation): String {
        // Fallback for missing new columns using the old | delimited format
        val legacyParts = entity.entityDetails?.split("|")

        if (entity.entityType.equals("attendances", ignoreCase = true)) {
            val status = legacyParts?.getOrNull(0)
            val datePart = legacyParts?.getOrNull(1) ?: entity.relatedDate?.toString()

            if (status != null && datePart != null) {
                return "$operationText Attendance • $status • ${formatDateForDetails(datePart)}"
            }
        }

        if (entity.entityType.equals("payments", ignoreCase = true)) {
            val amountStr = entity.amount?.toString() ?: legacyParts?.getOrNull(0)
            val datePart = legacyParts?.getOrNull(1) ?: entity.relatedDate?.toString()

            if (amountStr != null && datePart != null) {
                val amount = amountStr.toDoubleOrNull() ?: 0.0
                return "$operationText Payment • ${currencyFormat.format(amount)} • ${formatDateForDetails(datePart)}"
            }
        }

        if (entity.entityType.equals("students", ignoreCase = true)) {
            return "$operationText Student"
        }

        return "$operationText $entityText"
    }

    private fun formatDateForDetails(dateString: String): String {
        return try {
            // First check if it's epoch millis (new relatedDate column format, or passed from repository)
            val millis = dateString.toLongOrNull()
            if (millis != null) {
                return detailsDateFormatter.format(Date(millis)).uppercase()
            }

            // Check legacy YYYY-MM-DD format
            if (dateString.contains("-")) {
                val parts = dateString.split("-")
                if (parts.size == 3) {
                    val cal = Calendar.getInstance()
                    cal.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
                    return detailsDateFormatter.format(cal.time).uppercase()
                }
            }
            dateString
        } catch (_: Exception) {
            dateString
        }
    }
}
