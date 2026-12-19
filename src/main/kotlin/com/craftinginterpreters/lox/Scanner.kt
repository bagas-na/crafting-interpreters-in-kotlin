package com.craftinginterpreters.lox

class Scanner (val source: String) {
    private val tokens = mutableListOf<Token>()
    private var start = 0
    private var current = 0
    private var line = 1

    internal fun scanTokens() : List<Token> {
        while(!isAtEnd()) {
            // We are the beginning of the next lexeme.
            start = current
            scanToken()
        }

        tokens.add(Token(TokenType.EOF, "", null, line))
        return tokens
    }

    private fun isAtEnd(): Boolean {
        return current >= source.length
    }


    private fun scanToken() {
        val c: Char = advance()
        when (c) {
            '(' -> addToken(TokenType.LEFT_PAREN)
            ')' -> addToken(TokenType.RIGHT_PAREN)
            '{' -> addToken(TokenType.LEFT_BRACE)
            '}' -> addToken(TokenType.RIGHT_BRACE)
            ',' -> addToken(TokenType.COMMA)
            '.' -> addToken(TokenType.DOT)
            '-' -> addToken(TokenType.MINUS)
            '+' -> addToken(TokenType.PLUS)
            ';' -> addToken(TokenType.SEMICOLON)
            '*' -> addToken(TokenType.STAR)
            '!' -> addToken( if (match('=')) TokenType.BANG_EQUAL else TokenType.BANG)
            '=' -> addToken( if (match('=')) TokenType.EQUAL_EQUAL else TokenType.EQUAL)
            '<' -> addToken( if (match('=')) TokenType.LESS_EQUAL else TokenType.LESS)
            '>' -> addToken( if (match('=')) TokenType.GREATER_EQUAL else TokenType.GREATER)
            '/' -> {
                // A comment goes until the end of the line
                if (match('/')) {
                    while ((peek() != '\n') && !isAtEnd())
                        advance()
                }
                else addToken(TokenType.SLASH)
            }
            ' ' -> {}
            '\r' -> {}
            '\t' -> {}
            '\n' -> line++
            '"' -> string()
            else -> error(line, "Unexpected character.")
        }
    }

    private fun string() {
        while (peek() != '"' && !isAtEnd()) {
            if (peek() == '\n') line++
            advance()
        }

        if (isAtEnd()) {
            error(line, "Unterminated string.")
            return
        }

        // The closing ".
        advance()

        // Trim the surrounding quotes.
        val value = source.substring(start + 1, current - 1)
        addToken(TokenType.STRING, value)
    }

    private fun peek(): Char {
        return if (isAtEnd()) '\u0000' else source[current]
    }

    private fun match(expected: Char): Boolean {
        if (isAtEnd() || (source[current] != expected)) return false
        current++
        return true
    }

    private fun advance(): Char {
        val c = source[current]
        current++
        return c
    }

    private fun addToken(type: TokenType, literal: Any? = null) {
        val text = source.substring(start, current)
        tokens.add(Token(type, text, literal, line))
    }

}

