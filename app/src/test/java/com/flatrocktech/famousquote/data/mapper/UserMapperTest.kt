package com.flatrocktech.famousquote.data.mapper

import com.flatrocktech.famousquote.data.remote.dto.LoginResponseDto
import com.flatrocktech.famousquote.data.remote.dto.UserDto
import com.flatrocktech.famousquote.domain.model.User
import org.junit.Assert.assertEquals
import org.junit.Test

class UserMapperTest {

    private val expected = User(
        id = 1,
        username = "candidate",
        email = "candidate@famousquote.app",
        firstName = "Quiz",
        lastName = "Candidate",
    )

    @Test
    fun `user DTO maps to domain user`() {
        // Arrange
        val dto = UserDto(1, "candidate", "candidate@famousquote.app", "Quiz", "Candidate")

        // Act
        val user = dto.toUser()

        // Assert
        assertEquals(expected, user)
    }

    @Test
    fun `login response maps to domain user without tokens`() {
        // Arrange
        val dto = LoginResponseDto(1, "candidate", "candidate@famousquote.app", "Quiz", "Candidate", "a", "r")

        // Act
        val user = dto.toUser()

        // Assert
        assertEquals(expected, user)
    }
}
