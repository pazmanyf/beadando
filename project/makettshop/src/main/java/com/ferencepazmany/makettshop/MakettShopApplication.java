package com.ferencepazmany.makettshop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * A MakettShop alkalmazás belépési pontja.
 * Ez az osztály indítja el a Spring Boot alkalmazást.
 */
@SpringBootApplication
public class MakettShopApplication {

    /**
     * Az alkalmazás main metódusa.
     *
     * @param args parancssori argumentumok
     */
    public static void main(String[] args) {
        SpringApplication.run(MakettShopApplication.class, args);
    }

}
