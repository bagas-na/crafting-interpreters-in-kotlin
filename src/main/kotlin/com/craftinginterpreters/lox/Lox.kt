package com.craftinginterpreters.lox

import java.io.BufferedReader
import java.io.File
import java.io.IOException
import java.io.InputStreamReader
import java.util.*
import kotlin.system.exitProcess


fun main(args: Array<String>) {
    if (args.size > 1) {
        println("Usage: klox [script]")
        exitProcess(64)
    } else if (args.size == 1) {
        runFile(args[0])
    } else {
        runPrompt()
    }
}

private fun runFile(path: String) {
    val source = try {
        File(path).readText()
    } catch (e: IOException) {
        System.err.println("Could not read file '$path': ${e.message}")
        exitProcess(74)
    }
    run(source)

    // Indicate an error in the exit code.
    if (hadError) exitProcess(65)
}

private fun runPrompt() {
    val input = InputStreamReader(System.`in`)
    val reader = BufferedReader(input)

    while (true) {
        print("> ")
        val line = reader.readLine() ?: break
        run(line)
        hadError = false
    }
}

private fun run(source: String) {
    val scanner = Scanner(source)
    val tokens = scanner.tokens()

    // For now, just print the tokens
    for (tok in tokens) {
        println(tok)
    }
}

fun error(line: Int, message: String) {
    report(line, "", message)
}

private var hadError: Boolean = false

private fun report(line: Int, where: String, message: String) {
    println("[line $line] Error $where: $message")
    hadError = true
}
