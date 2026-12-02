package com.example.ai

data class ScrubResult(
    val sanitizedText: String,
    val redactedCount: Int
)

object PiiScrubber {
    private val phoneRegex = Regex("""(?:\+91[-\s]?)?[6-9]\d{9}\b""")
    private val aadhaarRegex = Regex("""\b\d{4}[\s-]?\d{4}[\s-]?\d{4}\b""")
    private val emailRegex = Regex("""[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}""")
    private val abhaRegex = Regex("""\b\d{2}-\d{4}-\d{4}-\d{4}\b""")
    private val namePrefixRegex = Regex("""(?i)\b(?:patient\s*name|name|mr\.|mrs\.|ms\.)\s*[:\-]?\s*[A-Z][a-z]+(?:\s+[A-Z][a-z]+)?""")

    fun scrub(input: String): ScrubResult {
        var count = 0
        var out = input

        listOf(abhaRegex, aadhaarRegex, phoneRegex, emailRegex, namePrefixRegex).forEach { regex ->
            val matches = regex.findAll(out).count()
            if (matches > 0) {
                count += matches
                out = regex.replace(out, "[REDACTED_PII]")
            }
        }
        return ScrubResult(sanitizedText = out, redactedCount = count)
    }
}
