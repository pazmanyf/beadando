package com.ferencepazmany.makettshop.service;

import com.ferencepazmany.makettshop.model.ProductType;
import com.ferencepazmany.makettshop.model.Product;
import com.ferencepazmany.makettshop.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;


import java.util.Optional;

/**
 * Service réteg a Product entitás üzleti logikájához.
 * Kapcsolatot biztosít a controller és a repository között.
 * 
 * @author Pázmány Ferenc
 * @version 1.0
 * @since 2025
 */
@Service
@RequiredArgsConstructor
public class ProductService {
    
    private final ProductRepository productRepository;
    
    /**
     * Összes termék lekérdezése.
     * 
     * @return az összes termék listája
     */
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    
    /**
     * Termék lekérdezése ID alapján.
     * 
     * @param id a termék azonosítója
     * @return a termék Optional-ben, ha létezik
     */
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }
    
    /**
     * Új termék mentése vagy meglévő frissítése.
     * 
     * @param product a mentendő termék
     * @return a mentett termék
     */
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }
    
    /**
     * Termék törlése ID alapján.
     * 
     * @param id a törlendő termék azonosítója
     */
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
    
    /**
     * Termékek szűrése és rendezése kombinált paraméterek alapján.
     * 
     * @param search név szerinti keresés
     * @param type típus szerinti szűrés
     * @param scale méretarány szerinti szűrés
     * @param minPrice minimum ár
     * @param maxPrice maximum ár
     * @param sort rendezési mód (price_asc, price_desc, scale_asc, scale_desc)
     * @return a szűrt és rendezett termékek listája
     */
    public List<Product> filterProducts(String search, ProductType type, Integer scale,
                                        Integer minPrice, Integer maxPrice, String sort) {
        // Szűrés a repository-ban
        List<Product> products = productRepository.findByFilters(search, type, scale, minPrice, maxPrice);
        
        // Rendezés
        if (sort != null) {
            products = switch (sort) {
                case "price_asc" -> products.stream()
                        .sorted((p1, p2) -> p1.getPrice().compareTo(p2.getPrice()))
                        .toList();
                case "price_desc" -> products.stream()
                        .sorted((p1, p2) -> p2.getPrice().compareTo(p1.getPrice()))
                        .toList();
                case "scale_asc" -> products.stream()
                        .sorted((p1, p2) -> p1.getScale().compareTo(p2.getScale()))
                        .toList();
                case "scale_desc" -> products.stream()
                        .sorted((p1, p2) -> p2.getScale().compareTo(p1.getScale()))
                        .toList();
                default -> products;
            };
        }
        
        return products;
    }

    /**
     * Összes eltérő méretarány lekérdezése.
     *
     * @return az egyedi méretarányok listája
     */
    public List<Integer> getAllScales() {
        return productRepository.findDistinctScales();
    }

    /**
     * Összes elérhető típus lekérdezése.
     *
     * @return a MiniatureType enum összes értéke
     */
    public List<ProductType> getAllTypes() {
        return List.of(ProductType.values());
    }
}
