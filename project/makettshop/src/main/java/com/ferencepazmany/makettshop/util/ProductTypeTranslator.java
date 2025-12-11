package com.ferencepazmany.makettshop.util;

import com.ferencepazmany.makettshop.model.ProductType;

import java.util.Map;

/**
 * Segédosztály a termék típusok magyar fordításához.
 *
 * @author Pázmány Ferenc
 * @version 1.0
 * @since 2025
 */
public class ProductTypeTranslator {
    
    private static final Map<ProductType, String> TRANSLATIONS = Map.of(
        ProductType.PLANE, "Repülőgép",
        ProductType.SHIP, "Hajó",
        ProductType.TANK, "Tank",
        ProductType.CAR, "Autó",
        ProductType.FIGURE, "Figura",
        ProductType.BUILDING, "Épület",
        ProductType.SCENERY, "Díszlet"
    );
    
    /**
     * ProductType enum magyarra fordítása.
     *
     * @param type a fordítandó típus
     * @return a magyar fordítás
     */
    public static String translate(ProductType type) {
        return TRANSLATIONS.getOrDefault(type, type.toString());
    }
}
