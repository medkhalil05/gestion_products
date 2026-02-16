package com.example.gestion_products.controller;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.launch.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.JobRestartException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/batch")
public class JobLauncherController {
    
    @Autowired
    private JobLauncher jobLauncher;
    
    @Autowired
    private Job importProductJob;
    
    /**
     * Endpoint pour lancer le job manuellement
     * POST http://localhost:8080/api/batch/start
     */
    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> startJob() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Créer des paramètres uniques pour chaque exécution
            JobParameters jobParameters = new JobParametersBuilder()
                .addLong("startAt", System.currentTimeMillis())
                .addDate("date", new Date())
                .toJobParameters();
            
            // Lancer le job
            org.springframework.batch.core.job.JobExecution jobExecution = jobLauncher.run(importProductJob, jobParameters);
            
            // Construire la réponse
            response.put("status", "SUCCESS");
            response.put("jobExecutionId", jobExecution.getId());
            response.put("jobStatus", jobExecution.getStatus().toString());
            response.put("startTime", jobExecution.getStartTime());
            response.put("endTime", jobExecution.getEndTime());
            response.put("exitStatus", jobExecution.getExitStatus().getExitCode());
            
            return ResponseEntity.ok(response);
            
        } catch (JobExecutionAlreadyRunningException e) {
            response.put("status", "ERROR");
            response.put("message", "Le job est déjà en cours d'exécution");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            
        } catch (JobRestartException e) {
            response.put("status", "ERROR");
            response.put("message", "Erreur lors du redémarrage du job");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            
        } catch (JobInstanceAlreadyCompleteException e) {
            response.put("status", "ERROR");
            response.put("message", "Cette instance du job est déjà terminée");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            
        } catch (InvalidJobParametersException e) {
            response.put("status", "ERROR");
            response.put("message", "Paramètres du job invalides");
            e.printStackTrace();
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
    
    /**
     * Endpoint pour lancer le job avec des paramètres personnalisés
     * POST http://localhost:8080/api/batch/start-with-params?fileName=products.csv
     */
    @PostMapping("/start-with-params")
    public ResponseEntity<Map<String, Object>> startJobWithParams(
            @RequestParam(required = false, defaultValue = "products.csv") String fileName) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            JobParameters jobParameters = new JobParametersBuilder()
                .addLong("startAt", System.currentTimeMillis())
                .addString("inputFileName", fileName)
                .toJobParameters();
            
            org.springframework.batch.core.job.JobExecution jobExecution = jobLauncher.run(importProductJob, jobParameters);
            
            response.put("status", "SUCCESS");
            response.put("jobExecutionId", jobExecution.getId());
            response.put("jobStatus", jobExecution.getStatus().toString());
            response.put("parameters", jobParameters.parameters());
            
            // Statistiques du job
            if (!jobExecution.getStepExecutions().isEmpty()) {
                var stepExecution = jobExecution.getStepExecutions().iterator().next();
                Map<String, Object> stats = new HashMap<>();
                stats.put("readCount", stepExecution.getReadCount());
                stats.put("writeCount", stepExecution.getWriteCount());
                stats.put("skipCount", stepExecution.getSkipCount());
                stats.put("commitCount", stepExecution.getCommitCount());
                response.put("statistics", stats);
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Endpoint pour obtenir des informations sur l'application
     * GET http://localhost:8080/api/batch/info
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, String>> getInfo() {
        Map<String, String> info = new HashMap<>();
        info.put("jobName", importProductJob.getName());
        info.put("description", "Job d'importation de produits depuis CSV vers base de données");
        info.put("status", "Ready to run");
        return ResponseEntity.ok(info);
    }
}
