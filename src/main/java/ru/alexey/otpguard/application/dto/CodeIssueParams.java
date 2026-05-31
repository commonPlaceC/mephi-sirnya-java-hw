package ru.alexey.otpguard.application.dto;

import ru.alexey.otpguard.core.TransportMode;

public record CodeIssueParams(String operationId, TransportMode channel, String destination) {
}
