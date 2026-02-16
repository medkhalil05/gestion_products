package com.example.gestion_products.listener;

import com.example.gestion_products.repository.ProductRepository;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class JobCompletionListener implements JobExecutionListener {
    
    private static final Logger log = LoggerFactory.getLogger(JobCompletionListener.class);
    
    @Autowired
    private ProductRepository productRepository;
    
    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("🚀 Job démarré: {}", jobExecution.getJobInstance().getJobName());
        log.info("📊 Nombre de produits en base AVANT: {}", productRepository.count());
    }
    
    @Override
    public void afterJob(JobExecution jobExecution) {
        if (jobExecution.getStatus() == BatchStatus.COMPLETED) {
            log.info("✅ Job terminé avec succès!");
            log.info("📊 Nombre de produits en base APRÈS: {}", productRepository.count());
            
            log.info("📈 Statistiques:");
            log.info("  - Items lus: {}", jobExecution.getStepExecutions().iterator().next().getReadCount());
            log.info("  - Items écrits: {}", jobExecution.getStepExecutions().iterator().next().getWriteCount());
            
            // Afficher quelques produits
            log.info("📦 Exemples de produits en base:");
            productRepository.findAll().stream()
                .limit(3)
                .forEach(p -> log.info("  - {}", p));
        }
    }
}
