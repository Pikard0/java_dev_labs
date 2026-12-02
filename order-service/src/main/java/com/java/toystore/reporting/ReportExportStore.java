package com.java.toystore.reporting;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class ReportExportStore {

    private final Path directory;

    public ReportExportStore(@Value("${toy-store.reporting.export-directory:./reports}") String directory) {
        this.directory = Paths.get(directory).toAbsolutePath().normalize();
    }

    public byte[] getOrCreate(String key, ReportWriter writer) {
        try {
            Files.createDirectories(directory);
            Path target = directory.resolve(key + ".pdf").normalize();
            if (!target.getParent().equals(directory)) {
                throw new IOException("Unsafe report path");
            }
            if (Files.exists(target)) {
                return Files.readAllBytes(target);
            }
            byte[] content = writer.write();
            Files.write(target, content);
            return content;
        } catch (IOException exception) {
            throw new ReportGenerationException("Не вдалося зберегти PDF-звіт", exception);
        }
    }

    @FunctionalInterface
    public interface ReportWriter {
        byte[] write();
    }
}
