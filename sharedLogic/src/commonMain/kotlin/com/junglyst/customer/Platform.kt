package com.junglyst.customer

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform