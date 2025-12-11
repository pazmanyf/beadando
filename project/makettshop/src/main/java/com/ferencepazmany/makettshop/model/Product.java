package com.ferencepazmany.makettshop.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Makett termék entitás.
 * Reprezentálja az egyes maketteket az adatbázisban.
 *
 * @author Pázmány Ferenc
 * @version 1.0
 * @since 2025
 */
@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    
    /**
     * Termék egyedi azonosítója.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * A termék neve.
     */
    @Column(nullable = false)
    private String name;
    
    /**
     * A mini makett típusa (pl. repülő, hajó, tank).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProductType type;

    /**
     * A makett méretarányának nevezője (pl. 72 az 1:72 esetén).
     */
    @Column(name = "product_scale", nullable = false)
    private Integer scale;

    /**
     * A termék ára forintban.
     */
    @Column(nullable = false)
    private Integer price;
}
