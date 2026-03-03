package com.nt.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.data.RepositoryItemReader;
import org.springframework.batch.item.data.builder.RepositoryItemReaderBuilder;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.PlatformTransactionManager;

import com.nt.binding.ElgibilityDetails;
import com.nt.entity.ElgibilityDetailsEntity;
import com.nt.processer.EDDetailsProcessor;
import com.nt.repository.IElgibilityDeterminationRepository;

@Configuration
@EnableBatchProcessing
public class BatchConfig {

    private final IElgibilityDeterminationRepository elgiRepo;
    private final EDDetailsProcessor processor;

    public BatchConfig(IElgibilityDeterminationRepository elgiRepo,
                       EDDetailsProcessor processor) {
        this.elgiRepo = elgiRepo;
        this.processor = processor;
    }

    @Bean
    public RepositoryItemReader<ElgibilityDetailsEntity> reader() {

        Map<String, Sort.Direction> sorts = new HashMap<>();
        sorts.put("caseNo", Sort.Direction.ASC);

        return new RepositoryItemReaderBuilder<ElgibilityDetailsEntity>()
                .name("repo-reader")
                .repository(elgiRepo)
                .methodName("findAll")
                .sorts(sorts)
                .build();
    }

    @Bean
    public FlatFileItemWriter<ElgibilityDetails> writer() {

        return new FlatFileItemWriterBuilder<ElgibilityDetails>()
                .name("file-writer")
                .resource(new FileSystemResource("beneficiaries_list.csv"))
                .delimited()
                .delimiter(",")
                .names("caseNo", "holderName", "holderSSN",
                        "planName", "planStatus",
                        "benifitAmt", "bankName", "accountNumber")
                .build();
    }

    @Bean
    public Step step1(JobRepository jobRepository,
                      PlatformTransactionManager transactionManager) {

        return new StepBuilder("step1", jobRepository)
                .<ElgibilityDetailsEntity, ElgibilityDetails>chunk(10, transactionManager)
                .reader(reader())
                .processor(processor)
                .writer(writer())
                .build();
    }

    @Bean
    public Job job1(JobRepository jobRepository, Step step1) {

        return new JobBuilder("job1", jobRepository)
                .incrementer(new RunIdIncrementer())
                .start(step1)
                .build();
    }
}