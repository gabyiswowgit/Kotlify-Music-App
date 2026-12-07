package utils

import java.time.Year

fun readNextInt(prompt: String = ""): Int {
    while (true) {
        print(prompt)
        val value = readln().trim().toIntOrNull()
        if (value != null) {
            return value
        }
        println("Please enter a valid integer.")
    }
}

fun readInt(
    prompt: String,
    range: IntRange,
): Int {
    while (true) {
        print("$prompt (${range.first}-${range.last}): ")
        val value = readln().trim().toIntOrNull()
        if (value != null && value in range) {
            return value
        }
        println("Error: enter a whole number between ${range.first} and ${range.last}")
    }
}

fun readString(prompt: String): String {
    while (true) {
        print("$prompt: ")
        val input = readln().trim()
        if (input.isNotEmpty()) {
            return input
        }
        println("Error: input cannot be empty")
    }
}

fun readStringOrKeep(
    prompt: String,
    current: String,
): String {
    print("$prompt [$current]: ")
    val input = readln().trim()
    return input.ifEmpty { current }
}

fun readYear(current: Int? = null): Int {
    val range = 1900..Year.now().value + 1
    while (true) {
        val hint = current?.let { " [$it]" } ?: ""
        print("Release year$hint: ")
        val input = readln().trim()
        if (input.isEmpty() && current != null) {
            return current
        }
        val year = input.toIntOrNull()
        if (year != null && year in range) {
            return year
        }
        println("Error: enter a year between ${range.first} and ${range.last}")
    }
}

fun readDuration(current: Int? = null): Int {
    while (true) {
        val hint = current?.let { " [%d:%02d]".format(it / 60, it % 60) } ?: ""
        print("Duration (mm:ss)$hint: ")
        val input = readln().trim()
        if (input.isEmpty() && current != null) {
            return current
        }
        val parts = input.split(":")
        val minutes = parts.getOrNull(0)?.toIntOrNull()
        val seconds = parts.getOrNull(1)?.toIntOrNull()
        if (parts.size == 2 && minutes != null && seconds != null &&
            minutes >= 0 && seconds in 0..59 && minutes * 60 + seconds > 0
        ) {
            return minutes * 60 + seconds
        }
        println("Error: use mm:ss, e.g. 3:45")
    }
}

fun readRating(current: Int? = null): Int? {
    while (true) {
        val hint = if (current == null) "Enter to skip" else "Enter to keep $current"
        print("Rating 1-5 ($hint): ")
        val input = readln().trim()
        if (input.isEmpty()) {
            return current
        }
        val rating = input.toIntOrNull()
        if (rating != null && rating in 1..5) {
            return rating
        }
        println("Error: rating must be between 1 and 5")
    }
}

fun readCostCents(current: Int? = null): Int {
    while (true) {
        val hint = current?.let { " [$it]" } ?: ""
        print("Play cost in cents$hint: ")
        val input = readln().trim()
        if (input.isEmpty() && current != null) {
            return current
        }
        val cents = input.toIntOrNull()
        if (cents != null && cents in 0..100000) {
            return cents
        }
        println("Error: cost must be between 0 and 100000 cents")
    }
}

fun confirm(prompt: String): Boolean {
    while (true) {
        print("$prompt (y/n): ")
        when (readln().trim().lowercase()) {
            "y", "yes" -> return true
            "n", "no" -> return false
            else -> println("Please enter y or n")
        }
    }
}
