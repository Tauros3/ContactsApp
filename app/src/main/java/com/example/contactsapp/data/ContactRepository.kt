package com.example.contactsapp.data

import kotlinx.coroutines.flow.Flow

class ContactRepository(private val dao: ContactDao) {

    fun getAllContacts(): Flow<List<ContactEntity>> = dao.getAllContactsFlow()

    fun searchContacts(query: String): Flow<List<ContactEntity>> {
        val q = "%${query}%"
        return dao.searchContactsFlow(q)
    }

    suspend fun addContact(contact: ContactEntity): Long = dao.insert(contact)

    suspend fun updateContact(contact: ContactEntity) = dao.update(contact)

    suspend fun deleteContact(contact: ContactEntity) = dao.delete(contact)

    suspend fun getContactById(id: Long) = dao.getById(id)
}