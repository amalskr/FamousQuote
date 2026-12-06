package com.flatrocktech.famousquote.data.mapper

import com.flatrocktech.famousquote.data.remote.dto.LoginResponseDto
import com.flatrocktech.famousquote.data.remote.dto.UserDto
import com.flatrocktech.famousquote.domain.model.User

fun UserDto.toUser(): User = User(
    id = id,
    username = username,
    email = email,
    firstName = firstName,
    lastName = lastName,
)

// Tokens stay in data, only the user fields reach domain
fun LoginResponseDto.toUser(): User = User(
    id = id,
    username = username,
    email = email,
    firstName = firstName,
    lastName = lastName,
)
