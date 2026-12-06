package com.flatrocktech.famousquote.data.remote.mock.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MockUsersTest {

    @Test
    fun `candidate has the expected credentials`() {
        // Arrange
        val expectedUsername = "candidate"
        val expectedPassword = "quiz2026"

        // Act
        val candidate = MockUsers.candidate

        // Assert
        assertEquals(expectedUsername, candidate.username)
        assertEquals(expectedPassword, candidate.password)
    }

    @Test
    fun `valid credentials find the candidate`() {
        // Arrange
        val username = "candidate"
        val password = "quiz2026"

        // Act
        val user = MockUsers.find(username, password)

        // Assert
        assertEquals(MockUsers.candidate, user)
    }

    @Test
    fun `wrong password finds nobody`() {
        // Arrange
        val username = "candidate"
        val password = "wrong"

        // Act
        val user = MockUsers.find(username, password)

        // Assert
        assertNull(user)
    }

    @Test
    fun `unknown username finds nobody`() {
        // Arrange
        val username = "someone"
        val password = "quiz2026"

        // Act
        val user = MockUsers.find(username, password)

        // Assert
        assertNull(user)
    }

    @Test
    fun `username match is case sensitive`() {
        // Arrange
        val username = "Candidate"
        val password = "quiz2026"

        // Act
        val user = MockUsers.find(username, password)

        // Assert
        assertNull(user)
    }

    @Test
    fun `password match is case sensitive`() {
        // Arrange
        val username = "candidate"
        val password = "QUIZ2026"

        // Act
        val user = MockUsers.find(username, password)

        // Assert
        assertNull(user)
    }

    @Test
    fun `empty input finds nobody`() {
        // Arrange
        val username = ""
        val password = ""

        // Act
        val user = MockUsers.find(username, password)

        // Assert
        assertNull(user)
    }

    @Test
    fun `known id finds the candidate`() {
        // Arrange
        val id = 1

        // Act
        val user = MockUsers.findById(id)

        // Assert
        assertEquals(MockUsers.candidate, user)
    }

    @Test
    fun `unknown id finds nobody`() {
        // Arrange
        val id = 99

        // Act
        val user = MockUsers.findById(id)

        // Assert
        assertNull(user)
    }
}
