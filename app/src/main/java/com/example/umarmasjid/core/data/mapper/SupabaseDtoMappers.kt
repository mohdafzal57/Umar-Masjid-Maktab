package com.example.umarmasjid.core.data.mapper

import com.example.umarmasjid.core.database.entity.AttendanceEntity
import com.example.umarmasjid.core.database.entity.AttendanceStatus
import com.example.umarmasjid.core.database.entity.PaymentEntity
import com.example.umarmasjid.core.database.entity.StudentEntity
import com.example.umarmasjid.core.network.model.AttendanceDto
import com.example.umarmasjid.core.network.model.PaymentDto
import com.example.umarmasjid.core.network.model.StudentDto
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime

fun StudentEntity.toDto(teacherId: String): StudentDto {
    return StudentDto(
        id = id,
        name = name,
        phoneNumber = phoneNumber,
        enrollmentDate = enrollmentDate.toString(), // Produces "YYYY-MM-DD"
        createdAt = Instant.ofEpochMilli(createdAt).toString(), // Produces ISO-8601 UTC
        updatedAt = Instant.ofEpochMilli(updatedAt).toString(),
        deletedAt = deletedAt?.let { Instant.ofEpochMilli(it).toString() },
        teacherId = teacherId
    )
}

fun StudentDto.toEntity(): StudentEntity {
    return StudentEntity(
        id = id,
        name = name,
        phoneNumber = phoneNumber,
        enrollmentDate = LocalDate.parse(enrollmentDate),
        // Use OffsetDateTime to parse strings with offsets (like +00:00), then convert to Instant
        createdAt = OffsetDateTime.parse(createdAt).toInstant().toEpochMilli(),
        updatedAt = OffsetDateTime.parse(updatedAt).toInstant().toEpochMilli(),
        deletedAt = deletedAt?.let { OffsetDateTime.parse(it).toInstant().toEpochMilli() }
    )
}

fun AttendanceEntity.toDto(): AttendanceDto {
    return AttendanceDto(
        id = id,
        studentId = studentId,
        attendanceDate = attendanceDate.toString(),
        attendanceStatus = attendanceStatus.name,
        createdAt = Instant.ofEpochMilli(createdAt).toString(), // Produces ISO-8601 UTC
        updatedAt = Instant.ofEpochMilli(updatedAt).toString(),
        deletedAt = deletedAt?.let { Instant.ofEpochMilli(it).toString() }
    )
}

fun AttendanceDto.toEntity(): AttendanceEntity {
    return AttendanceEntity(
        id = id,
        studentId = studentId,
        attendanceDate = LocalDate.parse(attendanceDate),
        attendanceStatus = AttendanceStatus.valueOf(attendanceStatus),
        // Use OffsetDateTime to parse strings with offsets (like +00:00), then convert to Instant
        createdAt = OffsetDateTime.parse(createdAt).toInstant().toEpochMilli(),
        updatedAt = OffsetDateTime.parse(updatedAt).toInstant().toEpochMilli(),
        deletedAt = deletedAt?.let { OffsetDateTime.parse(it).toInstant().toEpochMilli() }
    )
}

fun PaymentEntity.toDto(): PaymentDto {
    return PaymentDto(
        id = id,
        studentId = studentId,
        paymentDate = paymentDate.toString(),
        amount = amount,
        note = note,
        createdAt = Instant.ofEpochMilli(createdAt).toString(), // Produces ISO-8601 UTC
        updatedAt = Instant.ofEpochMilli(updatedAt).toString(),
        deletedAt = deletedAt?.let { Instant.ofEpochMilli(it).toString() }
    )
}

fun PaymentDto.toEntity(): PaymentEntity {
    return PaymentEntity(
        id = id,
        studentId = studentId,
        paymentDate = LocalDate.parse(paymentDate),
        amount = amount,
        note = note,
        // Use OffsetDateTime to parse strings with offsets (like +00:00), then convert to Instant
        createdAt = OffsetDateTime.parse(createdAt).toInstant().toEpochMilli(),
        updatedAt = OffsetDateTime.parse(updatedAt).toInstant().toEpochMilli(),
        deletedAt = deletedAt?.let { OffsetDateTime.parse(it).toInstant().toEpochMilli() }
    )
}
