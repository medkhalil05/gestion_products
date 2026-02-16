package com.example.gestion_products.processor;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.infrastructure.item.ItemProcessor;

import com.example.gestion_products.model.Product;

public class ProductProcessor implements ItemProcessor<Product, Product> {
    
    private static final Logger log = LoggerFactory.getLogger(ProductProcessor.class);
    
    @Override
    public Product process(Product product) throws Exception {
        // Appliquer une remise de 10% sur tous les produits
        Double originalPrice = product.getPrice();
        Double discountedPrice = originalPrice * 0.9;
        
        Product transformedProduct = new Product(
            product.getId(),
            product.getName().toUpperCase(), // Mettre le nom en majuscules
            discountedPrice,
            product.getCategory()
        );
        
        log.info("Transformation: {} ({}€) -> {} ({}€)", 
                 product.getName(), originalPrice,
                 transformedProduct.getName(), discountedPrice);
        
        return transformedProduct;
    }
}