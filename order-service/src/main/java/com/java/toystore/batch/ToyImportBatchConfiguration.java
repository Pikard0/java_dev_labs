package com.java.toystore.batch;

import com.java.toystore.domain.model.Toy;
import com.java.toystore.repository.ToyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.support.TaskExecutorJobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.LineMapper;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.support.CompositeItemProcessor;
import org.springframework.batch.item.data.RepositoryItemWriter;
import org.springframework.batch.item.data.builder.RepositoryItemWriterBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Arrays;

@Configuration
@RequiredArgsConstructor
public class ToyImportBatchConfiguration {

    private final JobRepository jobRepository;
    private final ToyImportProcessor processor;
    private final ToyImportSkipListener skipListener;
    private final ToyRepository toyRepository;

    @Bean
    public ImportState importState() {
        return new ImportState();
    }

    @Bean
    public JobLauncher importJobLauncher(TaskExecutor importTaskExecutor) throws Exception {
        TaskExecutorJobLauncher launcher = new TaskExecutorJobLauncher();
        launcher.setJobRepository(jobRepository);
        launcher.setTaskExecutor(importTaskExecutor);
        launcher.afterPropertiesSet();
        return launcher;
    }

    @Bean
    public TaskExecutor importTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(10);
        executor.setThreadNamePrefix("toy-import-");
        executor.initialize();
        return executor;
    }

    @Bean
    public Job toyImportJob(Step toyImportStep) {
        return new JobBuilder("toyImportJob", jobRepository)
                .start(toyImportStep)
                .build();
    }

    @Bean
    public Step toyImportStep(
            FlatFileItemReader<ImportRow> toyImportReader,
            RepositoryItemWriter<Toy> toyImportWriter,
            @Value("${toy-store.batch.chunk-size:10}") int chunkSize,
            @Value("${toy-store.batch.skip-limit:20}") int skipLimit) {
        return new StepBuilder("toyImportStep", jobRepository)
                .<ImportRow, Toy>chunk(chunkSize)
                .reader(toyImportReader)
                .processor(processor)
                .writer(toyImportWriter)
                .faultTolerant()
                .skip(InvalidImportRowException.class)
                .skipLimit(skipLimit)
                .listener(skipListener)
                .build();
    }

    @Bean
    @StepScope
    public FlatFileItemReader<ImportRow> toyImportReader(
            @Value("#{jobParameters['inputFile']}") String inputFile) {
        return new FlatFileItemReaderBuilder<ImportRow>()
                .name("toyImportReader")
                .resource(new org.springframework.core.io.FileSystemResource(Path.of(inputFile)))
                .linesToSkip(1)
                .lineMapper(importLineMapper())
                .build();
    }

    @Bean
    public LineMapper<ImportRow> importLineMapper() {
        return (line, lineNumber) -> {
            String[] values = Arrays.stream(line.split(",", -1)).map(String::trim).toArray(String[]::new);
            if (values.length != 7) throw new InvalidImportRowException("line " + lineNumber + " must have 7 columns");
            try {
                return new ImportRow(values[0], values[1], values[2], values[3], values[4],
                        new BigDecimal(values[5]), Integer.parseInt(values[6]));
            } catch (NumberFormatException exception) {
                throw new InvalidImportRowException("line " + lineNumber + " has invalid number");
            }
        };
    }

    @Bean
    public RepositoryItemWriter<Toy> toyImportWriter() {
        return new RepositoryItemWriterBuilder<Toy>().repository(toyRepository).methodName("save").build();
    }
}
