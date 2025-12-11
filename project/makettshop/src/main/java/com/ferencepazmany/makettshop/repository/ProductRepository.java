package com.ferencepazmany.makettshop.repository;

import com.ferencepazmany.makettshop.model.ProductType;
import com.ferencepazmany.makettshop.model.Product;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository a termékek adatbázis műveleteihez.
 *
 * @author Pázmány Ferenc
 * @version 1.0
 * @since 2025
 */
@Repository
public interface ProductRepository extends JpaRepository<@NonNull Product, @NonNull Long> {

    /**
     * Összes eltérő méretarány lekérdezése.
     *
     * @return az adatbázisban szereplő egyedi méretarányok listája
     */
    @Query("SELECT DISTINCT p.scale FROM Product p ORDER BY p.scale")
    List<Integer> findDistinctScales();
    
    /**
     * Kombinált szűrés dinamikus feltételekkel.
     * A null értékű paraméterek nem kerülnek figyelembe vételre.
     * 
     * @param name név szerinti keresés (részleges egyezés)
     * @param type típus szerinti szűrés
     * @param scale méretarány szerinti szűrés
     * @param minPrice minimum ár
     * @param maxPrice maximum ár
     * @return a szűrt termékek listája
     */
    @Query("SELECT p FROM Product p WHERE " +
           "(:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:type IS NULL OR p.type = :type) AND " +
           "(:scale IS NULL OR p.scale = :scale) AND " +
           "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR p.price <= :maxPrice)")
    List<Product> findByFilters(
            @Param("name") String name,
            @Param("type") ProductType type,
            @Param("scale") Integer scale,
            @Param("minPrice") Integer minPrice,
            @Param("maxPrice") Integer maxPrice
    );
    
}
