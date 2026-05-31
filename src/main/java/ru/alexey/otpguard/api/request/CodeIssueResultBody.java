package ru.alexey.otpguard.api.request;

public record CodeIssueResultBody(String operationId, String channel, String message) {
}
