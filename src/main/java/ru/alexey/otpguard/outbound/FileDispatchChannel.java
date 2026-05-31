package ru.alexey.otpguard.outbound;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;

import ru.alexey.otpguard.setup.CodeFileSettings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class FileDispatchChannel {

    private static final Logger log = LoggerFactory.getLogger(FileDispatchChannel.class);

    private final CodeFileSettings otpFileProperties;

    public FileDispatchChannel(CodeFileSettings otpFileProperties) {
        this.otpFileProperties = otpFileProperties;
    }

    public void persistLine(String operationId, String code) {
        String pathStr = otpFileProperties.path();
        if (pathStr == null || pathStr.isBlank()) {
            pathStr = "./generated-otp.txt";
        }
        Path path = Path.of(pathStr).toAbsolutePath().normalize();
        try {
            Files.createDirectories(path.getParent() != null ? path.getParent() : Path.of("."));
            String line = Instant.now() + " operationId=" + operationId + " code=" + code + System.lineSeparator();
            Files.writeString(
                    path,
                    line,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);
            log.info("OTP written to file {}", path);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write OTP file: " + path, e);
        }
    }
}
