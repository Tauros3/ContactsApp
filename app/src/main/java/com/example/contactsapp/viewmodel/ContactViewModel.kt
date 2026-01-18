package com.example.contactsapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.contactsapp.data.ContactEntity
import com.example.contactsapp.data.ContactRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ContactViewModel(private val repo: ContactRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow<String>("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // contactsFlow emits filtered list depending on searchQuery
    val contacts: StateFlow<List<ContactEntity>> = _searchQuery
        .debounce(200)
        .flatMapLatest { query ->
            if (query.isBlank()) repo.getAllContacts()
            else repo.searchContacts(query)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun addContact(contact: ContactEntity, onComplete: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repo.addContact(contact)
            onComplete(id)
        }
    }

    fun updateContact(contact: ContactEntity, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repo.updateContact(contact)
            onComplete()
        }
    }

    fun deleteContact(contact: ContactEntity, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repo.deleteContact(contact)
            onComplete()
        }
    }

    suspend fun getContactById(id: Long) = repo.getContactById(id)
}