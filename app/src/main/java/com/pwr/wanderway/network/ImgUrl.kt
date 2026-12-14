package com.pwr.wanderway.network

import com.pwr.wanderway.BuildConfig

object ImgUrl {
    fun getRouteImg(routeId: Int, type: RouteImageType, separateNotice: Boolean = false): String {
        val notice = if (separateNotice) "&notice=separate" else ""
        return "${BuildConfig.BACKEND_URL}/route/$routeId/img?imgtype=${type.type}$notice"
    }

    fun getPOIImg(poiId: Int): String {
        return "${BuildConfig.BACKEND_URL}/route/poi/$poiId/img"
    }
}

enum class RouteImageType(val type: String) {
    HYBRID("hybrid"),
    SATELLITE("satellite"),
    ROADMAP("roadmap"),
    TERRAIN("terrain")
}
