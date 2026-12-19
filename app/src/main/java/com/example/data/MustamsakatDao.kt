package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MustamsakatDao {
    // Family Members
    @Query("SELECT * FROM family_members ORDER BY id ASC")
    fun getAllFamilyMembers(): Flow<List<FamilyMemberEntity>>

    @Query("SELECT COUNT(*) FROM family_members")
    suspend fun getFamilyMemberCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFamilyMember(member: FamilyMemberEntity): Long

    @Delete
    suspend fun deleteFamilyMember(member: FamilyMemberEntity)

    // Saved Documents in Vault
    @Query("SELECT * FROM saved_documents ORDER BY createdAt DESC")
    fun getAllSavedDocuments(): Flow<List<SavedDocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedDocument(doc: SavedDocumentEntity): Long

    @Update
    suspend fun updateSavedDocument(doc: SavedDocumentEntity)

    @Delete
    suspend fun deleteSavedDocument(doc: SavedDocumentEntity)

    @Query("DELETE FROM saved_documents WHERE memberId = :memberId")
    suspend fun deleteDocumentsForMember(memberId: Long)

    // Custom Document Specifications
    @Query("SELECT * FROM custom_specs ORDER BY id ASC")
    fun getAllCustomSpecs(): Flow<List<CustomDocumentSpecEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomSpec(spec: CustomDocumentSpecEntity): Long

    @Delete
    suspend fun deleteCustomSpec(spec: CustomDocumentSpecEntity)
}
