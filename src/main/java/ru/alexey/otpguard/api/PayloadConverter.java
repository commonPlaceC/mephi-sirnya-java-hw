package ru.alexey.otpguard.api;

import java.util.List;

import ru.alexey.otpguard.application.dto.AccessTokenBundle;
import ru.alexey.otpguard.application.dto.SignInParams;
import ru.alexey.otpguard.application.dto.PolicyUpdateParams;
import ru.alexey.otpguard.application.dto.CodeIssueParams;
import ru.alexey.otpguard.application.dto.CodeIssueOutcome;
import ru.alexey.otpguard.application.dto.CodeCheckParams;
import ru.alexey.otpguard.application.dto.CodeCheckOutcome;
import ru.alexey.otpguard.application.dto.SignUpParams;
import ru.alexey.otpguard.application.dto.UserProfileSnapshot;
import ru.alexey.otpguard.api.request.SignInBody;
import ru.alexey.otpguard.api.request.SignInResultBody;
import ru.alexey.otpguard.api.request.PolicyPatchBody;
import ru.alexey.otpguard.api.request.CodeIssueBody;
import ru.alexey.otpguard.api.request.CodeIssueResultBody;
import ru.alexey.otpguard.api.request.CodeCheckBody;
import ru.alexey.otpguard.api.request.CodeCheckResultBody;
import ru.alexey.otpguard.api.request.SignUpBody;
import ru.alexey.otpguard.api.request.UserProfileBody;

public final class PayloadConverter {

    private PayloadConverter() {
    }

    public static SignUpParams toParams(SignUpBody request) {
        return new SignUpParams(
                request.login(),
                request.password(),
                request.role(),
                request.email(),
                request.phone(),
                request.telegramChatId());
    }

    public static SignInParams toSignInParams(SignInBody request) {
        return new SignInParams(request.login(), request.password());
    }

    public static SignInResultBody toResponse(AccessTokenBundle token) {
        return new SignInResultBody(token.tokenValue(), token.ttlSeconds());
    }

    public static PolicyUpdateParams toParams(PolicyPatchBody request) {
        return new PolicyUpdateParams(request.ttlSeconds(), request.codeLength());
    }

    public static CodeIssueParams toParams(CodeIssueBody request) {
        return new CodeIssueParams(request.operationId(), request.channel(), request.destination());
    }

    public static CodeCheckParams toParams(CodeCheckBody request) {
        return new CodeCheckParams(request.operationId(), request.code());
    }

    public static CodeIssueResultBody toResponse(CodeIssueOutcome result) {
        return new CodeIssueResultBody(result.operationId(), result.channel().name(), result.message());
    }

    public static CodeCheckResultBody toResponse(CodeCheckOutcome result) {
        return new CodeCheckResultBody(result.valid(), result.message());
    }

    public static UserProfileBody toResponse(UserProfileSnapshot summary) {
        return new UserProfileBody(
                summary.id(),
                summary.login(),
                summary.role(),
                summary.email(),
                summary.phone(),
                summary.telegramChatId());
    }

    public static List<UserProfileBody> toProfileBodies(List<UserProfileSnapshot> summaries) {
        return summaries.stream().map(PayloadConverter::toResponse).toList();
    }
}
