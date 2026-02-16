package com.example.gestion_products.controller;

import com.example.gestion_products.model.Product;
import com.example.gestion_products.repository.ProductRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    
    @Autowired
    private ProductRepository productRepository;
    
    // GET tous les produits
    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    
    // GET un produit par ID
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable String id) {
        return productRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    // GET produits par catégorie
    @GetMapping("/category/{category}")
    public List<Product> getProductsByCategory(@PathVariable String category) {
        return productRepository.findByCategory(category);
    }
    
    // GET produits par plage de prix
    @GetMapping("/price-range")
    public List<Product> getProductsByPriceRange(
            @RequestParam Double min, 
            @RequestParam Double max) {
        return productRepository.findByPriceRange(min, max);
    }
    
    // GET statistiques
    @GetMapping("/statistics")
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProducts", productRepository.count());
        stats.put("categoriesStats", productRepository.getStatisticsByCategory());
        return stats;
    }
    
    // DELETE tous les produits
    @DeleteMapping
    public ResponseEntity<String> deleteAllProducts() {
        productRepository.deleteAll();
        return ResponseEntity.ok("Tous les produits ont été supprimés");
    }

    // lancer le batch manuallement
    @PostMapping("/run-batch")
    public ResponseEntity<String> runBatch() {
        // Ici, vous pouvez injecter votre JobLauncher et Job pour lancer le batch
        
        return ResponseEntity.ok("Batch lancé (implémentation à faire)");
    }    
}
