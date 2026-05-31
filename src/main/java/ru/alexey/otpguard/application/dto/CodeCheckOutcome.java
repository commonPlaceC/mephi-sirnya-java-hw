package ru.alexey.otpguard.application.dto;

public record CodeCheckOutcome(boolean valid, String message) {
}
