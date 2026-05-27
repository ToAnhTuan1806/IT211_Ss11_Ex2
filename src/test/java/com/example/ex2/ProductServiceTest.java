package com.example.ex2;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Optional;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductService.ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void shouldAddStock_WhenProductExists() {
        ProductService.Product product = new ProductService.Product("P01", 10);

        when(productRepository.findById("P01")).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        int result = productService.updateStock("P01", 5);

        assertThat(result).isEqualTo(15);
        assertThat(product.getStockQuantity()).isEqualTo(15);

        verify(productRepository).findById("P01");
        verify(productRepository).save(product);
    }

    @Test
    void shouldSubtractStock_WhenProductExists() {
        ProductService.Product product = new ProductService.Product("P02", 20);

        when(productRepository.findById("P02")).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        int result = productService.updateStock("P02", -5);

        assertThat(result).isEqualTo(15);
        assertThat(product.getStockQuantity()).isEqualTo(15);

        verify(productRepository).findById("P02");
        verify(productRepository).save(product);
    }

    @Test
    void shouldThrowException_WhenSubtractMoreThanCurrentStock() {
        ProductService.Product product = new ProductService.Product("P03", 5);

        when(productRepository.findById("P03")).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productService.updateStock("P03", -10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Resulting stock would be negative");

        assertThat(product.getStockQuantity()).isEqualTo(5);

        verify(productRepository).findById("P03");
        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldThrowException_WhenProductNotFound() {
        when(productRepository.findById("P04")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateStock("P04", 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product not found with ID: P04");

        verify(productRepository).findById("P04");
        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldCallSave_WhenStockUpdatedSuccessfully() {
        ProductService.Product product = new ProductService.Product("P05", 30);

        when(productRepository.findById("P05")).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        productService.updateStock("P05", 10);

        verify(productRepository, times(1)).save(product);
    }
}