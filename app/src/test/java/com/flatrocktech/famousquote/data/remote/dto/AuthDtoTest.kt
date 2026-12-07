package com.flatrocktech.famousquote.data.remote.dto

import com.flatrocktech.famousquote.data.remote.networkJson
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthDtoTest {

    private fun jsonOf(text: String): JsonObject = Json.parseToJsonElement(text) as JsonObject

    @Test
    fun `login request encodes username and password`() {
        // Arrange
        val request = LoginRequestDto(username = "candidate", password = "quiz2026")

        // Act
        val json = networkJson.encodeToString(request)

        // Assert
        assertEquals(jsonOf("""{"username":"candidate","password":"quiz2026"}"""), jsonOf(json))
    }

    @Test
    fun `login response decodes user fields and tokens`() {
        // Arrange
        val json = """
            {"id":1,"username":"candidate","email":"candidate@famousquote.app",
             "firstName":"Quiz","lastName":"Candidate","accessToken":"a","refreshToken":"r"}
        """

        // Act
        val response = networkJson.decodeFromString<LoginResponseDto>(json)

        // Assert
        val expected = LoginResponseDto(1, "candidate", "candidate@famousquote.app", "Quiz", "Candidate", "a", "r")
        assertEquals(expected, response)
    }

    @Test
    fun `login response ignores unknown fields`() {
        // Arrange
        val json = """
            {"id":1,"username":"candidate","email":"e","firstName":"f","lastName":"l",
             "accessToken":"a","refreshToken":"r","gender":"female","image":"https://x"}
        """

        // Act
        val response = networkJson.decodeFromString<LoginResponseDto>(json)

        // Assert
        assertEquals(1, response.id)
    }

    @Test
    fun `refresh request encodes refresh token`() {
        // Arrange
        val request = RefreshRequestDto(refreshToken = "r")

        // Act
        val json = networkJson.encodeToString(request)

        // Assert
        assertEquals(jsonOf("""{"refreshToken":"r"}"""), jsonOf(json))
    }

    @Test
    fun `refresh response decodes both tokens`() {
        // Arrange
        val json = """{"accessToken":"a2","refreshToken":"r2"}"""

        // Act
        val response = networkJson.decodeFromString<RefreshResponseDto>(json)

        // Assert
        assertEquals(RefreshResponseDto("a2", "r2"), response)
    }

    @Test
    fun `user decodes all fields`() {
        // Arrange
        val json = """{"id":1,"username":"candidate","email":"e","firstName":"f","lastName":"l"}"""

        // Act
        val user = networkJson.decodeFromString<UserDto>(json)

        // Assert
        assertEquals(UserDto(1, "candidate", "e", "f", "l"), user)
    }
}
