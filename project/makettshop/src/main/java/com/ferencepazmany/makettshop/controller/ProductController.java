package com.ferencepazmany.makettshop.controller;

import com.ferencepazmany.makettshop.model.ProductType;
import com.ferencepazmany.makettshop.model.Product;
import com.ferencepazmany.makettshop.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller a Product entitáshoz.
 * Kezeli a HTTP kéréseket és válaszokat a termékekkel kapcsolatban.
 *
 * @author Pázmány Ferenc
 * @version 1.0
 * @since 2025
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProductController {
    
    private final ProductService productService;
    
    /**
     * Összes termék lekérdezése.
     * 
     * @return az összes termék listája HTTP 200 státusszal
     */
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }
    
    /**
     * Termék lekérdezése ID alapján.
     * 
     * @param id a termék azonosítója
     * @return a termék HTTP 200 státusszal, vagy 404 ha nem található
     */
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Új termék létrehozása.
     * 
     * @param product a létrehozandó termék
     * @return a létrehozott termék HTTP 201 státusszal
     */
    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        Product savedProduct = productService.saveProduct(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
    }
    
    /**
     * Meglévő termék frissítése.
     * 
     * @param id a frissítendő termék azonosítója
     * @param product a frissített adatok
     * @return a frissített termék HTTP 200 státusszal, vagy 404 ha nem található
     */
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        return productService.getProductById(id)
                .map(existingProduct -> {
                    product.setId(id);
                    Product updatedProduct = productService.saveProduct(product);
                    return ResponseEntity.ok(updatedProduct);
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Termék törlése ID alapján.
     * 
     * @param id a törlendő termék azonosítója
     * @return HTTP 204 státusz sikeres törlés esetén
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Termékek szűrése és rendezése egy végponton keresztül.
     * Támogatott paraméterek:
     * <ul>
     * <li>search: név szerinti keresés</li>
     * <li>type: típus szerinti szűrés</li>
     * <li>scale: méretarány szerinti szűrés</li>
     * <li>minPrice: minimum ár</li>
     * <li>maxPrice: maximum ár</li>
     * <li>sort: rendezés (price_asc, price_desc, scale_asc, scale_desc)</li>
     * </ul>
     *
     * @param search név szerinti keresés (opcionális)
     * @param type típus szerinti szűrés (opcionális)
     * @param scale méretarány szerinti szűrés (opcionális)
     * @param minPrice minimum ár (opcionális)
     * @param maxPrice maximum ár (opcionális)
     * @param sort rendezési mód (opcionális)
     * @return a szűrt és rendezett termékek listája HTTP 200 státusszal
     */
    @GetMapping("/filter")
    public ResponseEntity<List<Product>> filterProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) ProductType type,
            @RequestParam(required = false) Integer scale,
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice,
            @RequestParam(required = false) String sort) {
        return ResponseEntity.ok(productService.filterProducts(search, type, scale, minPrice, maxPrice, sort));
    }

    /**
     * Összes létező méretarány lekérdezése.
     *
     * @return az egyedi méretarányok listája HTTP 200 státusszal
     */
    @GetMapping("/scales")
    public ResponseEntity<List<Integer>> getAllScales() {
        return ResponseEntity.ok(productService.getAllScales());
    }

    /**
     * Összes elérhető makett típus lekérdezése.
     *
     * @return a típusok listája HTTP 200 státusszal
     */
    @GetMapping("/types")
    public ResponseEntity<List<ProductType>> getAllTypes() {
        return ResponseEntity.ok(productService.getAllTypes());
    }
    
}
