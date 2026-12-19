package com.example.data

import com.example.base.FirestoreEmulatorTestBase
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class CloudVaultRepositoryRuleTest : FirestoreEmulatorTestBase() {

    @Test
    fun saveAndReadUserProfile_whenSignedInAsOwner_succeeds() = runBlocking {
        val uid = signInTestUser("ali@example.com")
        val repository = CloudVaultRepository(firestore)

        val saveResult = withTimeout(5000L) {
            repository.saveUserProfile(
                uid = uid,
                displayName = "علي العراقي",
                email = "ali@example.com",
                photoUrl = "https://example.com/avatar.png",
                vaultDocCount = 2
            )
        }
        assertTrue("Profile creation should succeed: ${saveResult.exceptionOrNull()}", saveResult.isSuccess)

        val readResult = withTimeout(5000L) {
            repository.getUserProfile(uid)
        }
        assertTrue(readResult.isSuccess)
        val profile = readResult.getOrNull()
        assertNotNull(profile)
        assertEquals(uid, profile?.userId)
        assertEquals("علي العراقي", profile?.displayName)
    }

    @Test
    fun createAndListVaultRecords_whenSignedInAsOwner_succeeds() = runBlocking {
        val uid = signInTestUser("zainab@example.com")
        val repository = CloudVaultRepository(firestore)
        val docId = "doc_${UUID.randomUUID().toString().replace("-", "_")}"

        val createResult = withTimeout(5000L) {
            repository.createCloudVaultRecord(
                uid = uid,
                recordId = docId,
                memberName = "زينب",
                docSpecId = "national_id",
                docTitle = "البطاقة الوطنية الموحدة",
                categoryName = "IDS",
                widthMm = 85f,
                heightMm = 55f,
                twoSided = true
            )
        }
        assertTrue("Record creation should succeed: ${createResult.exceptionOrNull()}", createResult.isSuccess)

        val listResult = withTimeout(5000L) {
            repository.getCloudVaultRecords(uid)
        }
        assertTrue(listResult.isSuccess)
        val records = listResult.getOrThrow()
        assertTrue(records.any { it.id == docId && it.docTitle == "البطاقة الوطنية الموحدة" })
    }

    @Test
    fun observeCloudVaultRecords_emitsRealtimeUpdates() = runBlocking {
        val uid = signInTestUser("hassan@example.com")
        val repository = CloudVaultRepository(firestore)
        val docId = "doc_rt_${UUID.randomUUID().toString().replace("-", "_")}"

        val firstMatching = async {
            withTimeout(5000L) {
                repository.observeCloudVaultRecords(uid).first { list ->
                    list.any { it.id == docId }
                }
            }
        }

        withTimeout(5000L) {
            repository.createCloudVaultRecord(
                uid = uid,
                recordId = docId,
                memberName = "حسن",
                docSpecId = "passport",
                docTitle = "جواز السفر العراقي",
                categoryName = "TRAVEL",
                widthMm = 125f,
                heightMm = 88f,
                twoSided = false
            )
        }

        val emitted = firstMatching.await()
        assertTrue(emitted.any { it.id == docId && it.docTitle == "جواز السفر العراقي" })
    }

    @Test
    fun saveAndObserveAiGenerations_whenSignedInAsOwner_succeeds() = runBlocking {
        val uid = signInTestUser("noor@example.com")
        val repository = CloudVaultRepository(firestore)
        val genId = "gen_${UUID.randomUUID().toString().replace("-", "_")}"

        val saveResult = withTimeout(5000L) {
            repository.saveAiGenerationRecord(
                uid = uid,
                genId = genId,
                prompt = "بدلة رسمية كحلية وخلفية بيضاء",
                mode = "edit",
                modelName = "gemini-nano-banana-2.1"
            )
        }
        assertTrue("AI record creation should succeed: ${saveResult.exceptionOrNull()}", saveResult.isSuccess)

        val emitted = withTimeout(5000L) {
            repository.observeAiGenerations(uid).first { list ->
                list.any { it.id == genId }
            }
        }
        assertTrue(emitted.any { it.id == genId && it.mode == "edit" })
    }

    @Test
    fun getCloudVaultRecords_forAnotherUser_isDeniedByRules() = runBlocking {
        signInTestUser("attacker@example.com")
        val repository = CloudVaultRepository(firestore)

        val result = withTimeout(5000L) {
            repository.getCloudVaultRecords("victim_uid_999")
        }

        assertTrue(result.isFailure)
        val ex = result.exceptionOrNull()?.unwrapFirestoreException()
        assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, ex?.code)
    }

    @Test
    fun getUserProfile_whenSignedOut_isDeniedByRules() = runBlocking {
        auth.signOut()
        val repository = CloudVaultRepository(firestore)

        val result = withTimeout(5000L) {
            repository.getUserProfile("some_user_123")
        }
        assertTrue(result.isFailure)
        val ex = result.exceptionOrNull()?.unwrapFirestoreException()
        assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, ex?.code)
    }
}
