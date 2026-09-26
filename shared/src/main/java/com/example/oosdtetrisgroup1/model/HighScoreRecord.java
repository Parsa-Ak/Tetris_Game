package com.example.oosdtetrisgroup1.model;

/// Represents a high score in the system
///
/// @param name  The name of the user who got this score
/// @param score The score reached by the user
public record HighScoreRecord(String name, int score, String config) {
}
