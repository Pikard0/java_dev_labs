package com.java.toystore.batch;

import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/imports")
@RequiredArgsConstructor
public class BatchImportController {

    private final JobLauncher importJobLauncher;
    private final Job toyImportJob;
    private final JobExplorer jobExplorer;
    private final ImportRegistry importRegistry;
    private final ImportState importState;

    @Value("${toy-store.batch.import-directory:./batch/imports}")
    private String importDirectory;

    @PostMapping
    public ResponseEntity<Map<String, Object>> start(
            @RequestPart("file") MultipartFile file,
            @RequestParam(defaultValue = "false") boolean rerun) {
        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isBlank() || !originalName.equals(Path.of(originalName).getFileName().toString())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsafe file name");
        }
        if (!originalName.toLowerCase().endsWith(".csv")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only CSV files are accepted");
        }
        try {
            byte[] content = file.getBytes();
            String digest = digest(content);
            Long existing = importRegistry.findExisting(digest);
            if (existing != null && !rerun) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "This file was already imported with id " + existing);
            }
            Path directory = Paths.get(importDirectory).toAbsolutePath().normalize();
            Files.createDirectories(directory);
            Path target = directory.resolve(UUID.randomUUID() + "-" + originalName).normalize();
            if (!target.getParent().equals(directory)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsafe file path");
            }
            Files.write(target, content);
            var parameters = new org.springframework.batch.core.JobParametersBuilder()
                    .addString("inputFile", target.toString())
                    .addString("originalFileName", originalName)
                    .addString("importId", UUID.randomUUID().toString())
                    .toJobParameters();
            JobExecution execution = importJobLauncher.run(toyImportJob, parameters);
            importRegistry.remember(digest, execution.getId());
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of(
                    "id", execution.getId(), "status", execution.getStatus().name()));
        } catch (IOException | NoSuchAlgorithmException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not store CSV file", exception);
        } catch (org.springframework.batch.core.repository.JobExecutionAlreadyRunningException
                 | org.springframework.batch.core.repository.JobRestartException
                 | org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException
                 | org.springframework.batch.core.JobParametersInvalidException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Import could not be started", exception);
        }
    }

    @GetMapping("/{id}")
    public Map<String, Object> status(@PathVariable Long id) {
        JobExecution execution = jobExplorer.getJobExecution(id);
        if (execution == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Import was not found");
        }
        var step = execution.getStepExecutions().stream().findFirst().orElse(null);
        return Map.of(
                "id", id,
                "status", execution.getStatus().name(),
                "exitCode", execution.getExitStatus().getExitCode(),
                "read", step == null ? 0 : step.getReadCount(),
                "write", step == null ? 0 : step.getWriteCount(),
                "filter", step == null ? 0 : step.getFilterCount(),
                "skip", step == null ? 0 : step.getSkipCount(),
                "skipReasons", importState.skipReasons());
    }

    private String digest(byte[] content) throws NoSuchAlgorithmException {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
    }
}
