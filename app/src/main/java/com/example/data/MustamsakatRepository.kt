package com.example.data

import com.example.model.DocumentCategory
import com.example.model.DocumentSpec
import com.example.model.IraqiDocumentCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MustamsakatRepository(private val dao: MustamsakatDao) {

    val familyMembers: Flow<List<FamilyMemberEntity>> = dao.getAllFamilyMembers()
    val savedDocuments: Flow<List<SavedDocumentEntity>> = dao.getAllSavedDocuments()
    val customSpecsEntities: Flow<List<CustomDocumentSpecEntity>> = dao.getAllCustomSpecs()

    val allDocumentSpecs: Flow<List<DocumentSpec>> = dao.getAllCustomSpecs().map { customs ->
        val mappedCustoms = customs.map { entity ->
            val category = runCatching { DocumentCategory.valueOf(entity.categoryKey) }
                .getOrDefault(DocumentCategory.CUSTOM)
            DocumentSpec(
                id = "custom_${entity.id}",
                title = entity.title,
                widthMm = entity.widthMm,
                heightMm = entity.heightMm,
                category = category,
                defaultTwoSided = entity.defaultTwoSided,
                isCustom = true
            )
        }
        IraqiDocumentCatalog.builtInSpecs + mappedCustoms
    }

    suspend fun ensureDefaultMembersSeeded() {
        if (dao.getFamilyMemberCount() == 0) {
            dao.insertFamilyMember(
                FamilyMemberEntity(name = "مستمسكاتي الشخصية", relationLabel = "نفسي", badgeColorHex = 0xFF1F7A4D)
            )
            dao.insertFamilyMember(
                FamilyMemberEntity(name = "رب الأسرة / الأب", relationLabel = "الأب", badgeColorHex = 0xFFD9A93A)
            )
            dao.insertFamilyMember(
                FamilyMemberEntity(name = "الأم / الزوجة", relationLabel = "العائلة", badgeColorHex = 0xFF2563EB)
            )
            dao.insertFamilyMember(
                FamilyMemberEntity(name = "الأبناء", relationLabel = "الأبناء", badgeColorHex = 0xFF7C3AED)
            )
        }
    }

    suspend fun addFamilyMember(name: String, relation: String, colorHex: Long): Long {
        return dao.insertFamilyMember(
            FamilyMemberEntity(name = name, relationLabel = relation, badgeColorHex = colorHex)
        )
    }

    suspend fun deleteFamilyMember(member: FamilyMemberEntity) {
        dao.deleteDocumentsForMember(member.id)
        dao.deleteFamilyMember(member)
    }

    suspend fun saveDocumentToVault(doc: SavedDocumentEntity): Long {
        return dao.insertSavedDocument(doc)
    }

    suspend fun updateSavedDocument(doc: SavedDocumentEntity) {
        dao.updateSavedDocument(doc)
    }

    suspend fun deleteSavedDocument(doc: SavedDocumentEntity) {
        dao.deleteSavedDocument(doc)
    }

    suspend fun addCustomSpec(
        title: String,
        widthMm: Float,
        heightMm: Float,
        category: DocumentCategory,
        twoSided: Boolean
    ): Long {
        return dao.insertCustomSpec(
            CustomDocumentSpecEntity(
                title = title,
                widthMm = widthMm,
                heightMm = heightMm,
                categoryKey = category.name,
                defaultTwoSided = twoSided
            )
        )
    }

    suspend fun deleteCustomSpecById(specId: String) {
        val numericId = specId.removePrefix("custom_").toLongOrNull() ?: return
        val dummy = CustomDocumentSpecEntity(
            id = numericId,
            title = "",
            widthMm = 85f,
            heightMm = 55f,
            categoryKey = DocumentCategory.CUSTOM.name
        )
        dao.deleteCustomSpec(dummy)
    }
}
