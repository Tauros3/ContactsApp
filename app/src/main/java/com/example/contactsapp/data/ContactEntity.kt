package com.example.contactsapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long? = null,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String? = null
) {
    val fullName: String
        get() = "$firstName $lastName"
}