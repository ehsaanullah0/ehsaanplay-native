package com.ehsaan.play.data.repository

import com.ehsaan.play.core.network.TmdbApi
import com.ehsaan.play.feature.person.PersonEntity

class PersonRepository(
    private val api: TmdbApi
) {

    suspend fun fetchPersonData(personId: Long): PersonEntity? {
        val response = api.getPersonData(personId)

        val body = response.body() ?: return null

        return body
    }

}