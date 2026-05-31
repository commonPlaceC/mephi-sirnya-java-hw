package ru.alexey.otpguard.api;

import ru.alexey.otpguard.auth.AuthenticatedIdentity;
import ru.alexey.otpguard.application.VerificationOperations;
import ru.alexey.otpguard.api.request.CodeIssueBody;
import ru.alexey.otpguard.api.request.CodeIssueResultBody;
import ru.alexey.otpguard.api.request.CodeCheckBody;
import ru.alexey.otpguard.api.request.CodeCheckResultBody;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/otp")
@Tag(name = "OTP", description = "Только роль USER")
@SecurityRequirement(name = "BearerAuth")
public class VerificationEndpoint {

    private final VerificationOperations otpService;

    public VerificationEndpoint(VerificationOperations otpService) {
        this.otpService = otpService;
    }

    @PostMapping("/generate")
    @Operation(
            summary = "Сгенерировать и отправить OTP",
            description =
                    """
                            Создаёт OTP для `operationId`, сохраняет хеш в БД и доставляет код выбранным каналом.
                            `destination` можно не указывать, если контакт задан при регистрации.
                            Для `FILE` код пишется в файл (см. `otp.file.path` в application.yml).
                            """)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OTP создан и отправлен"),
            @ApiResponse(responseCode = "400", description = "Нет destination / неверные параметры", content =
            @Content),
            @ApiResponse(responseCode = "502", description = "Ошибка канала доставки", content = @Content),
            @ApiResponse(responseCode = "403", description = "Нет роли USER", content = @Content)
    })
    public CodeIssueResultBody generateOtp(
            @AuthenticationPrincipal AuthenticatedIdentity principal, @Valid @RequestBody CodeIssueBody request) {
        return PayloadConverter.toResponse(otpService.issueCode(principal.userId(), PayloadConverter.toParams(request)));
    }

    @PostMapping("/validate")
    @Operation(summary = "Проверить OTP", description = "Сверяет код с активной записью для `operationId` и помечает " +
            "её как USED.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Результат проверки в теле (`valid`: true/false)"),
            @ApiResponse(responseCode = "403", description = "Нет роли USER", content = @Content)
    })
    public CodeCheckResultBody validateOtp(
            @AuthenticationPrincipal AuthenticatedIdentity principal, @Valid @RequestBody CodeCheckBody request) {
        return PayloadConverter.toResponse(otpService.verifyCode(principal.userId(), PayloadConverter.toParams(request)));
    }
}
