package flashcards

import java.io.File
import java.io.FileNotFoundException

data class Flashcard(
    val term: String,
    var definition: String,
    var mistakes: Int
)

val logList = mutableListOf<String>()

fun println() {
    kotlin.io.println()
    logList.add("\n")
}

fun println(output: Any) {
    kotlin.io.println(output)
    logList.add(output.toString())
}

fun readln(): String {
    val input = kotlin.io.readln()
    logList.add(input)
    return input
}

fun main(args: Array<String>) {
    var action = ""
    var importFile: String? = null
    var exportFile: String? = null

    for (i in args.indices) {
        when (args[i]) {
            "-import" -> importFile = args.getOrNull(i + 1)
            "-export" -> exportFile = args.getOrNull(i + 1)
        }
    }

    val flashcardSet = mutableSetOf<Flashcard>()

    if (importFile != null) {
        val file = importFile
        try {
            val inputFile = File(file)
            var counter = 0
            inputFile.useLines { lines ->
                for (line in lines) {
                    val (term, definition, mistakes) = line.split(':')
                    val existing = flashcardSet.find { it.term == term }

                    if (existing != null) {
                        existing.definition = definition
                        existing.mistakes = mistakes.toInt()
                    } else {
                        flashcardSet.add(Flashcard(term, definition, mistakes.toInt()))
                    }
                    counter++
                }
            }
            println("$counter cards have been loaded.")
            println()
        } catch (_: FileNotFoundException) {
            println("File not found.")
        }
    }

    fun findCard(term: String) = flashcardSet.find { it.term == term }
    fun findCardByDefinition(definition: String) = flashcardSet.find { it.definition == definition }

    while (action != "exit") {
        println("Input the action (add, remove, import, export, ask, exit, log, hardest card, reset stats):")
        action = readln()

        when (action) {
            "add" -> {
                println("The card:")
                val term = readln()

                if (findCard(term) != null) {
                    println("The card \"$term\" already exists.")
                } else {
                    println("The definition of the card:")
                    val definition = readln()
                    if (findCardByDefinition(definition) != null) {
                        println("The definition \"$definition\" already exists.")
                    } else {
                        flashcardSet.add(Flashcard(term, definition, 0))
                        println("The pair (\"$term\":\"$definition\") has been added.")
                    }
                }

                println()
            }

            "remove" -> {
                println("Which card?")
                val term = readln()

                val removed = flashcardSet.removeIf { it.term == term }

                if (removed) {
                    println("The card has been removed.")
                } else {
                    println("Can't remove \"$term\": there is no such card.")
                }

                println()
            }

            "import" -> {
                println("File name:")
                val fileName = readln()

                try {
                    val inputFile = File(fileName)
                    var counter = 0
                    inputFile.useLines { lines ->
                        for (line in lines) {
                            val (term, definition, mistakes) = line.split(':')
                            val existing = flashcardSet.find { it.term == term }

                            if (existing != null) {
                                // Update definition and mistakes
                                existing.definition = definition
                                existing.mistakes = mistakes.toInt()
                            } else {
                                // Insert new card
                                flashcardSet.add(Flashcard(term, definition, mistakes.toInt()))
                            }
                            counter++
                        }
                    }

                    println("$counter cards have been loaded.")
                    println()
                } catch (_: FileNotFoundException) {
                    println("File not found.")
                }
            }

            "export" -> {
                println("File name:")
                val fileName = readln()
                val outputFile = File(fileName)
                val outputStr = StringBuilder()

                for ((term, definition, mistakes) in flashcardSet) {
                    outputStr.append("$term:$definition:$mistakes\n")
                }

                outputFile.writeText(outputStr.toString())
                println("${flashcardSet.size} cards have been saved.")
                println()
            }

            "ask" -> {
                if (flashcardSet.isEmpty()) {
                    println("There are no cards to ask.")
                    println()
                    continue
                }

                println("How many times to ask?")
                val numCards = readln().toInt()

                repeat(numCards) {
                    val card = flashcardSet.random()
                    println("Print the definition of \"${card.term}\".")
                    val guess = readln()

                    if (guess == card.definition) {
                        println("Correct!")
                    } else {
                        val otherCard = findCardByDefinition(guess)

                        if (otherCard != null) {
                            println("Wrong. The right answer is \"${card.definition}\", but your definition is correct for \"${otherCard.term}\".")
                        } else {
                            println("Wrong. The right answer is \"${card.definition}\".")
                        }

                        card.mistakes++
                    }
                }

                println()
            }

            "log" -> {
                println("File name:")
                File(readln()).writeText(logList.joinToString("\n", transform = { if (it == "\n") "" else it }))
                println("The log has been saved.")
                println()
            }

            "hardest card" -> {
                if (flashcardSet.isEmpty()) {
                    println("There are no cards with errors.")
                    println()
                    continue
                }

                val highestMistakes = flashcardSet.maxOf { it.mistakes }
                val highestCards = flashcardSet.filter { it.mistakes == highestMistakes }

                if (highestCards.isEmpty() || highestMistakes == 0) {
                    println("There are no cards with errors.")
                } else {
                    if (highestCards.size == 1) {
                        println("The hardest card is \"${highestCards.first().term}\". You have $highestMistakes errors answering it.")
                    } else {
                        val terms = highestCards.joinToString(separator = ", ") { "\"${it.term}\"" }
                        println("The hardest cards are $terms. You have $highestMistakes errors answering them.")
                    }
                }
                println()
            }

            "reset stats" -> {
                for (card in flashcardSet) {
                    card.mistakes = 0
                }
                println("Card statistics have been reset.")
                println()
            }
        }
    }

    if (exportFile != null) {
        val file = exportFile
        val outputFile = File(file)
        val outputStr = StringBuilder()

        for ((term, definition, mistakes) in flashcardSet) {
            outputStr.append("$term:$definition:$mistakes\n")
        }

        outputFile.writeText(outputStr.toString())
        println("${flashcardSet.size} cards have been saved.")
    }

    println("Bye bye!")
}
