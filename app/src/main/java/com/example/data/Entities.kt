package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "family_members")
data class FamilyMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val relationLabel: String,
    val badgeColorHex: Long = 0xFF1F7A4D
)

@Entity(tableName = "saved_documents")
data class SavedDocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: Long,
    val memberName: String,
    val docSpecId: String,
    val docTitle: String,
    val categoryName: String,
    val widthMm: Float,
    val heightMm: Float,
    val twoSided: Boolean,
    val frontImagePath: String?,
    val backImagePath: String?,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_specs")
data class CustomDocumentSpecEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val widthMm: Float,
    val heightMm: Float,
    val categoryKey: String,
    val defaultTwoSided: Boolean = true
)
