package ru.alexey.otpguard.outbound;

import ru.alexey.otpguard.core.TransportMode;
import org.springframework.stereotype.Component;

@Component
public class OutboundMessageHub {

    private final MailDispatchChannel emailOtpSender;
    private final SmppDispatchChannel smsOtpSender;
    private final TelegramDispatchChannel telegramOtpSender;
    private final FileDispatchChannel fileOtpWriter;

    public OutboundMessageHub(
            MailDispatchChannel emailOtpSender,
            SmppDispatchChannel smsOtpSender,
            TelegramDispatchChannel telegramOtpSender,
            FileDispatchChannel fileOtpWriter) {
        this.emailOtpSender = emailOtpSender;
        this.smsOtpSender = smsOtpSender;
        this.telegramOtpSender = telegramOtpSender;
        this.fileOtpWriter = fileOtpWriter;
    }

    public void routeMessage(
            TransportMode channel, String destination, String code, String operationId, String userLoginForTelegram) {
        switch (channel) {
            case EMAIL -> emailOtpSender.push(destination, code);
            case SMS -> smsOtpSender.push(destination, code);
            case TELEGRAM -> telegramOtpSender.push(destination, userLoginForTelegram, code);
            case FILE -> fileOtpWriter.persistLine(operationId, code);
            default -> throw new IllegalStateException("Unexpected value: " + channel);
        }
    }
}
