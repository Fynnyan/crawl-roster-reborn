package org.codecranachan.roster.domain.guild

import org.codecranachan.roster.api.apis.GuildsApiService
import org.codecranachan.roster.api.models.Guild
import org.codecranachan.roster.api.models.Guilds
import org.springframework.stereotype.Service

@Service
class GuildsApiServiceImp : GuildsApiService {
    override fun listGuilds(): Guilds {
        return Guilds(
            listOf(
                Guild("Test")
            )
        )
    }
}