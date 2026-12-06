package com.flatrocktech.famousquote.data.remote.mock.auth

// User record held by the mock server, password included
data class User(
    val id: Int,
    val username: String,
    val password: String,
    val email: String,
    val firstName: String,
    val lastName: String,
)

object MockUsers {

    val candidate = User(
        id = 1,
        username = "candidate",
        password = "quiz2026",
        email = "candidate@famousquote.app",
        firstName = "Quiz",
        lastName = "Candidate",
    )

    private val all = listOf(candidate)

    // Exact match on username and password, null for anything else
    fun find(username: String, password: String): User? {
        return all.firstOrNull { it.username == username && it.password == password }
    }

    fun findById(id: Int): User? {
        return all.firstOrNull { it.id == id }
    }
}
