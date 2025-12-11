package com.ferencepazmany.makettshop.unit;

import com.ferencepazmany.makettshop.model.ProductType;
import com.ferencepazmany.makettshop.model.Product;
import com.ferencepazmany.makettshop.repository.ProductRepository;
import com.ferencepazmany.makettshop.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tesztek a ProductService osztályhoz.
 * Mockolt repository-val teszteli az üzleti logikát.
 *
 * @author Pázmány Ferenc
 * @version 1.0
 * @since 2025
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

	@Mock
	private ProductRepository productRepository;

	@InjectMocks
	private ProductService productService;

	private List<Product> testProducts;

	/**
	 * Inicializálja a teszt adatokat minden teszt előtt.
	 */
	@BeforeEach
	void setUp() {
		testProducts = Arrays.asList(
				new Product(1L, "Spitfire Mk.IX", ProductType.PLANE, 48, 18990),
				new Product(2L, "Bismarck csatahajó", ProductType.SHIP, 350, 24990),
				new Product(3L, "Sherman Firefly", ProductType.TANK, 72, 12990),
				new Product(4L, "F-16 Viper", ProductType.PLANE, 72, 15990)
		);
	}

	/**
	 * Teszteli, hogy az összes termék lekérdezése működik.
	 */
	@Test
	void getAllProducts_ReturnsAllProducts() {
		when(productRepository.findAll()).thenReturn(testProducts);

		List<Product> result = productService.getAllProducts();

		assertThat(result).hasSize(4);
		verify(productRepository).findAll();
	}

	/**
	 * Teszteli, hogy létező ID esetén visszaadja a terméket.
	 */
	@Test
	void getProductById_ExistingId_ReturnsProduct() {
		Product product = testProducts.getFirst();
		when(productRepository.findById(1L)).thenReturn(Optional.of(product));

		Optional<Product> result = productService.getProductById(1L);

		assertThat(result).isPresent();
		assertThat(result.get().getName()).isEqualTo("Spitfire Mk.IX");
		verify(productRepository).findById(1L);
	}

	/**
	 * Teszteli, hogy új termék mentése visszaadja a mentett terméket.
	 */
	@Test
	void saveProduct_ValidProduct_ReturnsSavedProduct() {
		Product newProduct = new Product(null, "Tiger I", ProductType.TANK, 35, 16990);
		Product savedProduct = new Product(5L, "Tiger I", ProductType.TANK, 35, 16990);
		when(productRepository.save(newProduct)).thenReturn(savedProduct);

		Product result = productService.saveProduct(newProduct);

		assertThat(result.getId()).isEqualTo(5L);
		assertThat(result.getName()).isEqualTo("Tiger I");
		verify(productRepository).save(newProduct);
	}

	/**
	 * Teszteli, hogy a termék törlése meghívja a repository törlés metódust.
	 */
	@Test
	void deleteProduct_ValidId_CallsRepositoryDelete() {
		Long id = 1L;

		productService.deleteProduct(id);

		verify(productRepository).deleteById(id);
	}

	/**
	 * Teszteli a típus szerinti szűrést.
	 */
	@Test
	void filterProducts_WithTypeFilter_ReturnsFilteredProducts() {
		List<Product> planes = Arrays.asList(testProducts.get(0), testProducts.get(3));
		when(productRepository.findByFilters(null, ProductType.PLANE, null, null, null))
				.thenReturn(planes);

		List<Product> result = productService.filterProducts(null, ProductType.PLANE, null, null, null, null);

		assertThat(result).hasSize(2);
		assertThat(result).allMatch(p -> p.getType() == ProductType.PLANE);
	}

	/**
	 * Teszteli az ár szerinti növekvő rendezést.
	 */
	@Test
	void filterProducts_WithPriceAscSort_ReturnsSortedProducts() {
		when(productRepository.findByFilters(null, null, null, null, null))
				.thenReturn(testProducts);

		List<Product> result = productService.filterProducts(null, null, null, null, null, "price_asc");

		assertThat(result)
				.extracting(Product::getPrice)
				.containsExactly(12990, 15990, 18990, 24990);
	}

	/**
	 * Teszteli az ár szerinti csökkenő rendezést.
	 */
	@Test
	void filterProducts_WithPriceDescSort_ReturnsSortedProducts() {
		when(productRepository.findByFilters(null, null, null, null, null))
				.thenReturn(testProducts);

		List<Product> result = productService.filterProducts(null, null, null, null, null, "price_desc");

		assertThat(result)
				.extracting(Product::getPrice)
				.containsExactly(24990, 18990, 15990, 12990);
	}

	/**
	 * Teszteli a méretarány szerinti növekvő rendezést.
	 */
	@Test
	void filterProducts_WithScaleAscSort_ReturnsSortedProducts() {
		when(productRepository.findByFilters(null, null, null, null, null))
				.thenReturn(testProducts);

		List<Product> result = productService.filterProducts(null, null, null, null, null, "scale_asc");

		assertThat(result)
				.extracting(Product::getScale)
				.containsExactly(48, 72, 72, 350);
	}

	/**
	 * Teszteli az egyedi méretarányok lekérdezését.
	 */
	@Test
	void getAllScales_ReturnsDistinctScales() {
		List<Integer> scales = Arrays.asList(35, 48, 72, 144, 350);
		when(productRepository.findDistinctScales()).thenReturn(scales);


		List<Integer> result = productService.getAllScales();


		assertThat(result).hasSize(5);
		assertThat(result).containsExactly(35, 48, 72, 144, 350);
	}

	@Test
	void getAllTypes_ReturnsAllProductTypes() {
		List<ProductType> result = productService.getAllTypes();

		assertThat(result).containsExactlyInAnyOrder(ProductType.values());
		assertThat(result).contains(ProductType.PLANE, ProductType.SHIP, ProductType.TANK);
	}

	/**
	 * Teszteli, hogy üres repository esetén üres listát ad vissza.
	 */
	@Test
	void getAllProducts_EmptyRepository_ReturnsEmptyList() {
		when(productRepository.findAll()).thenReturn(Collections.emptyList());


		List<Product> result = productService.getAllProducts();


		assertThat(result).isEmpty();
		verify(productRepository).findAll();
	}

	@Test
	void getProductById_NonExistingId_ReturnsEmpty() {
		when(productRepository.findById(999L)).thenReturn(Optional.empty());

		Optional<Product> result = productService.getProductById(999L);

		assertThat(result).isEmpty();
		verify(productRepository).findById(999L);
	}

	/**
	 * Teszteli, hogy nincs találat esetén üres listát ad vissza.
	 */
	@Test
	void filterProducts_NoMatchingProducts_ReturnsEmptyList() {
		when(productRepository.findByFilters(any(), any(), any(), any(), any()))
				.thenReturn(Collections.emptyList());


		List<Product> result = productService.filterProducts("NonExistent", null, null, null, null, null);


		assertThat(result).isEmpty();
	}

	@Test
	void filterProducts_WithInvalidSort_ReturnsUnsortedList() {
		when(productRepository.findByFilters(null, null, null, null, null))
				.thenReturn(testProducts);

		List<Product> result = productService.filterProducts(null, null, null, null, null, "invalid_sort");

		assertThat(result).hasSize(4);
		assertThat(result).isEqualTo(testProducts);
	}

	/**
	 * Teszteli, hogy null rendezés esetén az eredeti sorrendet adja vissza.
	 */
	@Test
	void filterProducts_WithNullSort_ReturnsOriginalOrder() {
		when(productRepository.findByFilters(null, null, null, null, null))
				.thenReturn(testProducts);


		List<Product> result = productService.filterProducts(null, null, null, null, null, null);


		assertThat(result).hasSize(4);
		assertThat(result).isEqualTo(testProducts);
	}

	@Test
	void getAllScales_EmptyRepository_ReturnsEmptyList() {
		when(productRepository.findDistinctScales()).thenReturn(Collections.emptyList());

		List<Integer> result = productService.getAllScales();

		assertThat(result).isEmpty();
	}

	/**
	 * Teszteli, hogy minden paraméterrel a helyes repository metódust hívja meg.
	 */
	@Test
	void filterProducts_WithAllParameters_CallsRepositoryCorrectly() {
		when(productRepository.findByFilters("Spitfire", ProductType.PLANE, 72, 10000, 20000))
				.thenReturn(Collections.singletonList(testProducts.get(0)));


		List<Product> result = productService.filterProducts(
				"Spitfire", ProductType.PLANE, 72, 10000, 20000, "price_asc"
		);


		verify(productRepository).findByFilters("Spitfire", ProductType.PLANE, 72, 10000, 20000);
		assertThat(result).isNotNull();
	}
}
