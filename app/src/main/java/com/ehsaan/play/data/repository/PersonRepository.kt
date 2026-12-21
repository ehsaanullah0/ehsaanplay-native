package com.ehsaan.play.data.repository

import com.ehsaan.play.core.network.PersonCreditDto
import com.ehsaan.play.core.network.TmdbApi
import com.ehsaan.play.feature.person.PersonEntity

class PersonRepository(
    private val api: TmdbApi
) {
    suspend fun fetchPersonData(personId: Long): PersonEntity? {
        val response = api.getPersonData(personId)
        return response.body()
    }

    suspend fun fetchPersonCredits(personId: Long): List<PersonCreditDto> {
        val response = api.getPersonCombinedCredits(personId)
        if (!response.isSuccessful) return emptyList()
        return response.body()?.cast
            ?.distinctBy { "${it.media_type}_${it.id}" }
            ?.sortedByDescending { it.vote_average }
            ?.take(20)
            ?: emptyList()
    }
}
