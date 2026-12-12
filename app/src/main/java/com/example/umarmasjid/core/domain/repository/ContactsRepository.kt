package com.example.umarmasjid.core.domain.repository

import com.example.umarmasjid.core.model.Contact

interface ContactsRepository {
    suspend fun getContacts(): List<Contact>
}
