package com.ferencepazmany.makettshop.integration;

import tools.jackson.databind.ObjectMapper;
import com.ferencepazmany.makettshop.model.Product;
import com.ferencepazmany.makettshop.model.ProductType;
import com.ferencepazmany.makettshop.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tesztek a ProductController REST API-hoz.
 * Valós Spring Boot kontextusban futnak, H2 adatbázissal.
 *
 * @author Pázmány Ferenc
 * @version 1.0
 * @since 2025
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Inicializálja a teszt környezetet minden teszt előtt.
     * Törli az adatbázist és betölti a teszt adatokat.
     */
    @BeforeEach
    void setUp() {
        productRepository.deleteAll();

        productRepository.save(new Product(null, "Spitfire Mk.IX", ProductType.PLANE, 48, 18990));
        productRepository.save(new Product(null, "Bismarck csatahajó", ProductType.SHIP, 350, 24990));
        productRepository.save(new Product(null, "Sherman Firefly", ProductType.TANK, 72, 12990));
        productRepository.save(new Product(null, "F-16 Viper", ProductType.PLANE, 72, 15990));
    }

    /**
     * Teszteli, hogy az összes termék lekérdezése működik-e.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void getAllProducts_ReturnsAllProducts() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].name").exists())
                .andExpect(jsonPath("$[0].type").exists())
                .andExpect(jsonPath("$[0].scale").exists())
                .andExpect(jsonPath("$[0].price").exists());
    }

    /**
     * Teszteli, hogy üres adatbázis esetén üres tömböt ad vissza.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void getAllProducts_EmptyDatabase_ReturnsEmptyArray() throws Exception {
        productRepository.deleteAll();

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    /**
     * Teszteli, hogy létező ID alapján visszaadja a terméket.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void getProductById_ExistingId_ReturnsProduct() throws Exception {
        Product product = productRepository.findAll().getFirst();

        mockMvc.perform(get("/api/products/{id}", product.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(product.getId()))
                .andExpect(jsonPath("$.name").value(product.getName()))
                .andExpect(jsonPath("$.type").value(product.getType().toString()))
                .andExpect(jsonPath("$.scale").value(product.getScale()))
                .andExpect(jsonPath("$.price").value(product.getPrice()));
    }

    /**
     * Teszteli, hogy nem létező ID esetén 404-et ad vissza.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void getProductById_NonExistingId_Returns404() throws Exception {
        mockMvc.perform(get("/api/products/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    /**
     * Teszteli, hogy új termék létrehozása 201-et és a létrehozott terméket adja vissza.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void createProduct_ValidProduct_Returns201AndCreatedProduct() throws Exception {
        Product newProduct = new Product(null, "Tiger I", ProductType.TANK, 35, 16990);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newProduct)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Tiger I"))
                .andExpect(jsonPath("$.type").value("TANK"))
                .andExpect(jsonPath("$.scale").value(35))
                .andExpect(jsonPath("$.price").value(16990));
    }

    /**
     * Teszteli, hogy új termék mentésre kerül az adatbázisba.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void createProduct_ValidProduct_ProductIsSavedInDatabase() throws Exception {
        Product newProduct = new Product(null, "P-51 Mustang", ProductType.PLANE, 48, 17990);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newProduct)))
                .andExpect(status().isCreated());

        long count = productRepository.findAll().stream()
                .filter(p -> p.getName().equals("P-51 Mustang"))
                .count();

        assert count == 1;
    }

    /**
     * Teszteli, hogy létező ID esetén frissíti a terméket és 200-at ad vissza.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void updateProduct_ExistingId_Returns200AndUpdatedProduct() throws Exception {
        Product existingProduct = productRepository.findAll().getFirst();
        Long productId = existingProduct.getId();

        Product updatedProduct = new Product(productId, "Updated Name", ProductType.SHIP, 100, 99999);

        mockMvc.perform(put("/api/products/{id}", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedProduct)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(productId))
                .andExpect(jsonPath("$.name").value("Updated Name"))
                .andExpect(jsonPath("$.type").value("SHIP"))
                .andExpect(jsonPath("$.scale").value(100))
                .andExpect(jsonPath("$.price").value(99999));
    }

    /**
     * Teszteli, hogy nem létező ID esetén 404-et ad vissza.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void updateProduct_NonExistingId_Returns404() throws Exception {
        Product updatedProduct = new Product(999L, "Non-existent", ProductType.TANK, 72, 10000);

        mockMvc.perform(put("/api/products/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedProduct)))
                .andExpect(status().isNotFound());
    }

    /**
     * Teszteli, hogy a frissítés ténylegesen megtörténik az adatbázisban.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void updateProduct_ExistingId_ProductIsUpdatedInDatabase() throws Exception {
        Product existingProduct = productRepository.findAll().getFirst();
        Long productId = existingProduct.getId();

        Product updatedProduct = new Product(productId, "Database Check", ProductType.PLANE, 144, 5000);

        mockMvc.perform(put("/api/products/{id}", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedProduct)))
                .andExpect(status().isOk());

        Product savedProduct = productRepository.findById(productId).orElseThrow();
        assert savedProduct.getName().equals("Database Check");
        assert savedProduct.getScale() == 144;
        assert savedProduct.getPrice() == 5000;
    }

    /**
     * Teszteli, hogy létező ID törlése 204-et ad vissza.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void deleteProduct_ExistingId_Returns204() throws Exception {
        Product product = productRepository.findAll().getFirst();
        Long productId = product.getId();

        mockMvc.perform(delete("/api/products/{id}", productId))
                .andExpect(status().isNoContent());
    }

    /**
     * Teszteli, hogy a törlés ténylegesen megtörténik az adatbázisban.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void deleteProduct_ExistingId_ProductIsDeletedFromDatabase() throws Exception {
        Product product = productRepository.findAll().getFirst();
        Long productId = product.getId();

        mockMvc.perform(delete("/api/products/{id}", productId))
                .andExpect(status().isNoContent());

        assert productRepository.findById(productId).isEmpty();
    }

    /**
     * Teszteli, hogy nem létező ID esetén is 204-et ad vissza (idempotens művelet).
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void deleteProduct_NonExistingId_Returns204() throws Exception {
        mockMvc.perform(delete("/api/products/{id}", 999L))
                .andExpect(status().isNoContent());
    }

    /**
     * Teszteli, hogy szűrők nélkül minden terméket visszaad.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void filterProducts_NoFilters_ReturnsAllProducts() throws Exception {
        mockMvc.perform(get("/api/products/filter"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(4)));
    }

    /**
     * Teszteli a típus szerinti szűrést.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void filterProducts_ByType_ReturnsFilteredProducts() throws Exception {
        mockMvc.perform(get("/api/products/filter")
                        .param("type", "PLANE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].type", everyItem(is("PLANE"))));
    }

    /**
     * Teszteli a méretarány szerinti szűrést.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void filterProducts_ByScale_ReturnsFilteredProducts() throws Exception {
        mockMvc.perform(get("/api/products/filter")
                        .param("scale", "72"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].scale", everyItem(is(72))));
    }

    /**
     * Teszteli a név szerinti keresést.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void filterProducts_BySearch_ReturnsMatchingProducts() throws Exception {
        mockMvc.perform(get("/api/products/filter")
                        .param("search", "Spitfire"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].name", containsString("Spitfire")));
    }

    /**
     * Teszteli a minimum ár szerinti szűrést.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void filterProducts_ByMinPrice_ReturnsProductsAbovePrice() throws Exception {
        mockMvc.perform(get("/api/products/filter")
                        .param("minPrice", "15000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[*].price", everyItem(greaterThanOrEqualTo(15000))));
    }

    /**
     * Teszteli a maximum ár szerinti szűrést.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void filterProducts_ByMaxPrice_ReturnsProductsBelowPrice() throws Exception {
        mockMvc.perform(get("/api/products/filter")
                        .param("maxPrice", "15000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].price", everyItem(lessThanOrEqualTo(15000))));
    }

    /**
     * Teszteli az ártartomány szerinti szűrést.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void filterProducts_ByPriceRange_ReturnsProductsInRange() throws Exception {
        mockMvc.perform(get("/api/products/filter")
                        .param("minPrice", "13000")
                        .param("maxPrice", "20000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].price", everyItem(greaterThanOrEqualTo(13000))))
                .andExpect(jsonPath("$[*].price", everyItem(lessThanOrEqualTo(20000))));
    }

    /**
     * Teszteli az ár szerinti növekvő rendezést.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void filterProducts_SortByPriceAsc_ReturnsSortedProducts() throws Exception {
        mockMvc.perform(get("/api/products/filter")
                        .param("sort", "price_asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].price").value(12990))
                .andExpect(jsonPath("$[1].price").value(15990))
                .andExpect(jsonPath("$[2].price").value(18990))
                .andExpect(jsonPath("$[3].price").value(24990));
    }

    /**
     * Teszteli az ár szerinti csökkenő rendezést.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void filterProducts_SortByPriceDesc_ReturnsSortedProducts() throws Exception {
        mockMvc.perform(get("/api/products/filter")
                        .param("sort", "price_desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].price").value(24990))
                .andExpect(jsonPath("$[1].price").value(18990))
                .andExpect(jsonPath("$[2].price").value(15990))
                .andExpect(jsonPath("$[3].price").value(12990));
    }

    /**
     * Teszteli a méretarány szerinti növekvő rendezést.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void filterProducts_SortByScaleAsc_ReturnsSortedProducts() throws Exception {
        mockMvc.perform(get("/api/products/filter")
                        .param("sort", "scale_asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].scale").value(48))
                .andExpect(jsonPath("$[3].scale").value(350));
    }

    /**
     * Teszteli a méretarány szerinti csökkenő rendezést.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void filterProducts_SortByScaleDesc_ReturnsSortedProducts() throws Exception {
        mockMvc.perform(get("/api/products/filter")
                        .param("sort", "scale_desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].scale").value(350))
                .andExpect(jsonPath("$[3].scale").value(48));
    }

    /**
     * Teszteli a kombinált szűrést és rendezést.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void filterProducts_CombinedFiltersAndSort_ReturnsCorrectResults() throws Exception {
        mockMvc.perform(get("/api/products/filter")
                        .param("type", "PLANE")
                        .param("maxPrice", "20000")
                        .param("sort", "price_asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[*].type", everyItem(is("PLANE"))))
                .andExpect(jsonPath("$[*].price", everyItem(lessThanOrEqualTo(20000))));
    }

    /**
     * Teszteli, hogy nincs találat esetén üres tömböt ad vissza.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void filterProducts_NoMatchingResults_ReturnsEmptyArray() throws Exception {
        mockMvc.perform(get("/api/products/filter")
                        .param("search", "NonExistentProduct"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    /**
     * Teszteli az egyedi méretarányok lekérdezését.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void getAllScales_ReturnsDistinctScales() throws Exception {
        mockMvc.perform(get("/api/products/scales"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$", hasItem(48)))
                .andExpect(jsonPath("$", hasItem(72)))
                .andExpect(jsonPath("$", hasItem(350)));
    }

    /**
     * Teszteli, hogy üres adatbázis esetén üres tömböt ad vissza.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void getAllScales_EmptyDatabase_ReturnsEmptyArray() throws Exception {
        productRepository.deleteAll();

        mockMvc.perform(get("/api/products/scales"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    /**
     * Teszteli az összes típus lekérdezését.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void getAllTypes_ReturnsAllProductTypes() throws Exception {
        mockMvc.perform(get("/api/products/types"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(7)))
                .andExpect(jsonPath("$", hasItem("PLANE")))
                .andExpect(jsonPath("$", hasItem("SHIP")))
                .andExpect(jsonPath("$", hasItem("TANK")))
                .andExpect(jsonPath("$", hasItem("CAR")))
                .andExpect(jsonPath("$", hasItem("FIGURE")))
                .andExpect(jsonPath("$", hasItem("BUILDING")))
                .andExpect(jsonPath("$", hasItem("SCENERY")));
    }

    /**
     * Teszteli, hogy érvénytelen JSON esetén 400-at ad vissza.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void createProduct_InvalidJson_Returns400() throws Exception {
        String invalidJson = "{ invalid json }";

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    /**
     * Teszteli, hogy frissítésnél érvénytelen JSON esetén 400-at ad vissza.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void updateProduct_InvalidJson_Returns400() throws Exception {
        Product existingProduct = productRepository.findAll().getFirst();
        String invalidJson = "{ invalid json }";

        mockMvc.perform(put("/api/products/{id}", existingProduct.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    /**
     * Teszteli, hogy érvénytelen ID formátum esetén 400-at ad vissza.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void getProductById_InvalidIdFormat_Returns400() throws Exception {
        mockMvc.perform(get("/api/products/{id}", "invalid"))
                .andExpect(status().isBadRequest());
    }

    /**
     * Teszteli, hogy érvénytelen típus érték esetén 400-at ad vissza.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void filterProducts_InvalidTypeValue_Returns400() throws Exception {
        mockMvc.perform(get("/api/products/filter")
                        .param("type", "INVALID_TYPE"))
                .andExpect(status().isBadRequest());
    }

    /**
     * Teszteli, hogy hiányzó Content-Type esetén 415-öt ad vissza.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void createProduct_MissingContentType_Returns415() throws Exception {
        Product newProduct = new Product(null, "Test Product", ProductType.TANK, 72, 10000);

        mockMvc.perform(post("/api/products")
                        .content(objectMapper.writeValueAsString(newProduct)))
                .andExpect(status().isUnsupportedMediaType());
    }

    /**
     * Teszteli, hogy a CORS engedélyezve van.
     *
     * @throws Exception ha a MockMvc kérés sikertelen
     */
    @Test
    void getAllProducts_CorsEnabled_ReturnsCorrectHeaders() throws Exception {
        mockMvc.perform(get("/api/products")
                        .header("Origin", "http://localhost:3000"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Access-Control-Allow-Origin"));
    }
}
