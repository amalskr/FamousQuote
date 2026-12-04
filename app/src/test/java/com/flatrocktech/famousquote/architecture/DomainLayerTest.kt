package com.flatrocktech.famousquote.architecture

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DomainLayerTest {

    private val forbiddenImports = listOf(
        "android.",
        "androidx.",
        "io.ktor.",
        "okhttp3.",
        "org.koin.",
        "coil3.",
        "kotlinx.serialization.",
        "com.flatrocktech.famousquote.data.",
        "com.flatrocktech.famousquote.presentation.",
    )

    // Domain must stay pure Kotlin: no Android, HTTP, DI or outer layer imports
    @Test
    fun `domain package has no android or framework imports`() {
        // Arrange
        val domainDir = File("src/main/java/com/flatrocktech/famousquote/domain")

        // Act
        val violations = domainDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .flatMap { file ->
                file.readLines()
                    .filter { line -> line.startsWith("import ") }
                    .filter { line -> forbiddenImports.any { line.removePrefix("import ").startsWith(it) } }
                    .map { "${file.name}: $it" }
            }
            .toList()

        // Assert
        assertTrue("Domain layer violations:\n${violations.joinToString("\n")}", violations.isEmpty())
    }
}
