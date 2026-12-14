package com.pwr.wanderway.data.model.api.forum

data class ForumSearchDTO(
    val posts: List<PublicPost>,
    val hasMore: Boolean
)
