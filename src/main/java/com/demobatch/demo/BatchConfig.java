package com.demobatch.demo;

import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.SkipListener;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.support.ListItemReader;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@EnableBatchProcessing
public class BatchConfig {

    private int contador = 0;
    
    
    @Bean
    public CommandLineRunner run(JobLauncher jobLauncher, Job job) {
        return args -> {
            jobLauncher.run(job, new JobParameters());
        };
    }
    

    @Bean
    public Job job(JobRepository jobRepository, Step step) {
        return new JobBuilder("miJob", jobRepository)
                .start(step)
                .build()
                ;
    }

    @Bean
    public Step step(JobRepository jobRepository, PlatformTransactionManager tx) {
        return new StepBuilder("miStep", jobRepository)
                .<Integer, Integer>chunk(3, tx)
                .reader(reader())
                .processor(processor())
                .writer(writer())
                
                
               /**
                .faultTolerant()
                .skip(RuntimeException.class)
                .listener(skipListener())
                .skipLimit(1)
                .retry(RuntimeException.class)
                .retryLimit(2)
               */
                .build();
    }
    
    @Bean
    public SkipListener<Integer, Integer> skipListener() {
        return new SkipListener<Integer, Integer>() {
        	private final Logger log = LoggerFactory.getLogger("SkipListener");

            @Override
            public void onSkipInRead(Throwable t) {
            	log.error("Error al leer: " + t.getMessage());
            }

            @Override
            public void onSkipInProcess(Integer item, Throwable t) {
            	log.error("Error procesando item: " + item);
            }

            @Override
            public void onSkipInWrite(Integer item, Throwable t) {
                log.error("Error escribiendo item: " + item);
            }
        };
    }


     @Bean
    public ItemReader<Integer> reader() {
        return new ListItemReader<>(Arrays.asList(1,2,3,4,5,6,7,8,9));
    }

    @Bean
    public ItemProcessor<Integer, Integer> processor() {
        return item -> {
           

            // 🔥 fallo intencional
            if (item == 5) {
                throw new RuntimeException("Fallo simulado");
            }

            return item * 2;
        };
    }

    @Bean
    public ItemWriter<Integer> writer() {
        return item -> System.out.println("Escribiendo: " + item);
    }
    
}