package ru.alexey.otpguard.application.dto;

public record AccessTokenBundle(String tokenValue, long ttlSeconds) {
}
