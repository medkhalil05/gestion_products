package com.example.gestion_products.config;


import java.io.File;

import javax.sql.DataSource;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.FlatFileItemWriter;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.BeanWrapperFieldExtractor;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineAggregator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

import com.example.gestion_products.model.Product;
import com.example.gestion_products.processor.ProductProcessor;

@Configuration
public class BatchConfiguration {
    
    // 1. READER - Lit le fichier CSV d'entrée
    @Bean
    public FlatFileItemReader<Product> reader() {
        return new FlatFileItemReaderBuilder<Product>()
            .name("productItemReader")
            .resource(new ClassPathResource("input/products.csv"))
            .delimited()
            .names("id", "name", "price", "category")
            .linesToSkip(1) // Ignorer la ligne d'en-tête
            .fieldSetMapper(new BeanWrapperFieldSetMapper<>() {{
                setTargetType(Product.class);
            }})
            .build();
    }
    
    // 2. PROCESSOR - Transforme les données
    @Bean
    public ProductProcessor processor() {
        return new ProductProcessor();
    }
    
    // 3. WRITER - Écrit dans un fichier CSV de sortie
    @Bean
    public FlatFileItemWriter<Product> writer() {
        File outputFile = new File("output/products-output.csv");
        
        // Créer le dossier parent
        outputFile.getParentFile().mkdirs();
        
        System.out.println("📝 Fichier de sortie sera créé ici: " + outputFile.getAbsolutePath());
        
        return new FlatFileItemWriterBuilder<Product>()
            .name("productItemWriter")
            .resource(new FileSystemResource(outputFile))
            .lineAggregator(new DelimitedLineAggregator<>() {{
                setDelimiter(",");
                setFieldExtractor(new BeanWrapperFieldExtractor<>() {{
                    setNames(new String[]{"id", "name", "price", "category"});
                }});
            }})
            .headerCallback(writer -> writer.write("id,name,price,category"))
            .build();
    }

     @Bean
    public JdbcBatchItemWriter<Product> databaseWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<Product>()
            .dataSource(dataSource)
            .sql("INSERT INTO products (id, name, price, category) VALUES (:id, :name, :price, :category)")
            .beanMapped()
            .build();
    }
    
    // 4. STEP - Définit une étape du Job
    @Bean
    public Step step1(JobRepository jobRepository,
                      PlatformTransactionManager transactionManager,
                      FlatFileItemReader<Product> reader,
                      ProductProcessor processor,
                      FlatFileItemWriter<Product> writer,
                      JdbcBatchItemWriter<Product> databaseWriter) {
        return new StepBuilder("step1", jobRepository)
            .<Product, Product>chunk(3) // Traite 3 items à la fois
            .reader(reader)
            .processor(processor)
            .writer(writer)
            .writer(databaseWriter)
            .build();
    }
    
    // 5. JOB - Définit le Job complet
    @Bean
    public Job importProductJob(JobRepository jobRepository,
                                Step step1) {
        return new JobBuilder("importProductJob", jobRepository)
            .incrementer(new RunIdIncrementer())
            .flow(step1)
            .end()
            .build();
    }
}