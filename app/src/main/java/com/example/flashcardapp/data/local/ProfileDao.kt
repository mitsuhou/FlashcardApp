package com.example.flashcardapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.flashcardapp.domain.isDuplicateProfileName
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles ORDER BY displayName, id")
    fun observeProfiles(): Flow<List<Profile>>

    @Query("SELECT * FROM profiles")
    suspend fun getProfiles(): List<Profile>

    @Query("SELECT * FROM profiles WHERE id = :profileId")
    suspend fun getProfile(profileId: Long): Profile?

    @Insert
    suspend fun insertProfile(profile: Profile): Long

    @Query("UPDATE profiles SET displayName = :displayName WHERE id = :profileId")
    suspend fun renameProfile(profileId: Long, displayName: String): Int

    @Query("DELETE FROM profiles WHERE id = :profileId")
    suspend fun deleteProfile(profileId: Long): Int

    @Transaction
    suspend fun insertUniqueProfile(profile: Profile): Long? {
        val existingNames = getProfiles().map { it.displayName }
        if (isDuplicateProfileName(profile.displayName, existingNames)) return null
        return insertProfile(profile)
    }

    @Transaction
    suspend fun renameUniqueProfile(profileId: Long, displayName: String): Boolean {
        val existingNames = getProfiles().filter { it.id != profileId }.map { it.displayName }
        if (isDuplicateProfileName(displayName, existingNames)) return false
        return renameProfile(profileId, displayName) == 1
    }
}
