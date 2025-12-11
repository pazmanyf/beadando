package com.ferencepazmany.makettshop.controller;

import com.ferencepazmany.makettshop.model.Product;
import com.ferencepazmany.makettshop.model.ProductType;
import com.ferencepazmany.makettshop.service.ProductService;
import com.ferencepazmany.makettshop.util.ProductTypeTranslator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Web Controller a termékek megjelenítéséhez és kezeléséhez.
 * Server-side rendering Thymeleaf-fel.
 *
 * @author Pázmány Ferenc
 * @version 1.0
 * @since 2025
 */
@Controller
@RequiredArgsConstructor
public class WebController {

    private final ProductService productService;

    /**
     * Főoldal megjelenítése terméklistával és szűrési lehetőségekkel.
     * Támogatott szűrési és rendezési paraméterek:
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
     * @param admin admin mód jelzése (opcionális, alapértelmezett: false)
     * @param model a Thymeleaf model objektum
     * @return az index nézet neve
     */
    @GetMapping("/")
    public String index(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) ProductType type,
            @RequestParam(required = false) Integer scale,
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false, defaultValue = "false") Boolean admin,
            Model model) {

        List<Product> products;
        if (search != null || type != null || scale != null || minPrice != null || maxPrice != null || sort != null) {
            products = productService.filterProducts(search, type, scale, minPrice, maxPrice, sort);
        } else {
            products = productService.getAllProducts();
        }

        model.addAttribute("products", products);
        model.addAttribute("types", productService.getAllTypes());
        model.addAttribute("scales", productService.getAllScales());
        model.addAttribute("isAdmin", admin);

        Map<ProductType, String> typeTranslations = productService.getAllTypes().stream()
                .collect(Collectors.toMap(t -> t, ProductTypeTranslator::translate));
        model.addAttribute("typeNames", typeTranslations);

        model.addAttribute("searchFilter", search != null ? search : "");
        model.addAttribute("typeFilter", type);
        model.addAttribute("scaleFilter", scale);
        model.addAttribute("minPriceFilter", minPrice != null ? minPrice : "");
        model.addAttribute("maxPriceFilter", maxPrice != null ? maxPrice : "");
        model.addAttribute("sortFilter", sort != null ? sort : "");

        return "index";
    }

    /**
     * Új termék létrehozására szolgáló űrlap megjelenítése.
     *
     * @param model a Thymeleaf model objektum
     * @return a product-form nézet neve
     */
    @GetMapping("/product/new")
    public String newProductForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("types", productService.getAllTypes());
        model.addAttribute("isEdit", false);

        Map<ProductType, String> typeTranslations = productService.getAllTypes().stream()
                .collect(Collectors.toMap(t -> t, ProductTypeTranslator::translate));
        model.addAttribute("typeNames", typeTranslations);

        return "product-form";
    }

    /**
     * Meglévő termék szerkesztésére szolgáló űrlap megjelenítése.
     *
     * @param id a szerkesztendő termék azonosítója
     * @param model a Thymeleaf model objektum
     * @return a product-form nézet neve, vagy átirányítás a főoldalra ha a termék nem található
     */
    @GetMapping("/product/edit/{id}")
    public String editProductForm(@PathVariable Long id, Model model) {
        return productService.getProductById(id)
                .map(product -> {
                    model.addAttribute("product", product);
                    model.addAttribute("types", productService.getAllTypes());
                    model.addAttribute("isEdit", true);

                    Map<ProductType, String> typeTranslations = productService.getAllTypes().stream()
                            .collect(Collectors.toMap(t -> t, ProductTypeTranslator::translate));
                    model.addAttribute("typeNames", typeTranslations);

                    return "product-form";
                })
                .orElse("redirect:/");
    }

    /**
     * Termék mentése (új létrehozása vagy meglévő frissítése).
     *
     * @param product a mentendő termék adatai
     * @param admin admin mód jelzése az átirányításhoz (opcionális, alapértelmezett: false)
     * @return átirányítás a főoldalra az admin paraméterrel
     */
    @PostMapping("/product/save")
    public String saveProduct(@ModelAttribute Product product,
                              @RequestParam(required = false, defaultValue = "false") Boolean admin) {
        productService.saveProduct(product);
        return "redirect:/?admin=" + admin;
    }

    /**
     * Termék törlése ID alapján.
     *
     * @param id a törlendő termék azonosítója
     * @param admin admin mód jelzése az átirányításhoz (opcionális, alapértelmezett: false)
     * @return átirányítás a főoldalra az admin paraméterrel
     */
    @PostMapping("/product/delete/{id}")
    public String deleteProduct(@PathVariable Long id,
                                @RequestParam(required = false, defaultValue = "false") Boolean admin) {
        productService.deleteProduct(id);
        return "redirect:/?admin=" + admin;
    }
}