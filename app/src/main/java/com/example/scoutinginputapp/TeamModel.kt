package com.example.scoutinginputapp

data class Team(
    val id: String = java.util.UUID.randomUUID().toString(),
    val number: String,
    val name: String,
)
