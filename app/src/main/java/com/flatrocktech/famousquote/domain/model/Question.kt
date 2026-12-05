package com.flatrocktech.famousquote.domain.model

// A quote and the author names shown with it
data class Question(
    val quote: Quote,
    val authors: List<String>, // Binary: 1 name, Multiple choice: 3 names
) {
    fun isRealAuthor(author: String): Boolean {
        return author == quote.author
    }
}
