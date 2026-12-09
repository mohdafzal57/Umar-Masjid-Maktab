package com.example.umarmasjid.core.data.repository

import android.content.Context
import android.provider.ContactsContract
import com.example.umarmasjid.core.domain.model.Contact
import com.example.umarmasjid.core.domain.repository.ContactsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AndroidContactsRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : ContactsRepository {
    override suspend fun getContacts(): List<Contact> = withContext(Dispatchers.IO) {
        val contacts = mutableListOf<Contact>()
        val resolver = context.contentResolver
        resolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
            ),
            null,
            null,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC",
        )?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numberIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            while (cursor.moveToNext()) {
                val name = cursor.getString(nameIndex)
                val number = cursor.getString(numberIndex).replace("\\s".toRegex(), "")
                if (!name.isNullOrBlank() && number.isNotBlank()) {
                    contacts += Contact(name = name, phoneNumber = number)
                }
            }
        }
        contacts.distinctBy(Contact::phoneNumber)
    }
}
