package com.example.clauseapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
