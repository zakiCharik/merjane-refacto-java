package com.nimbleways.springboilerplate.services.implementations;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(SpringExtension.class)
@UnitTest
public class MyUnitTests {

    @Mock
    private NotificationService notificationService;
    @Mock
    private ProductRepository productRepository;
    @InjectMocks
    private ProductService productService;

    @Test
    public void notifyDelaySavesLeadTimeAndSendsDelayNotification() {
        // GIVEN
        Product product = new Product(null, 15, 0, "NORMAL", "RJ45 Cable", null, null, null);

        Mockito.when(productRepository.save(product)).thenReturn(product);

        // WHEN
        productService.notifyDelay(product.getLeadTime(), product);

        // THEN
        assertEquals(0, product.getAvailable());
        assertEquals(15, product.getLeadTime());
        Mockito.verify(productRepository, Mockito.times(1)).save(product);
        Mockito.verify(notificationService, Mockito.times(1)).sendDelayNotification(product.getLeadTime(), product.getName());
    }

    @Test
    public void normalProductWithAvailableStockIsDecremented() {
        Product product = new Product(null, 15, 3, "NORMAL", "USB Cable", null, null, null);

        productService.processProduct(product);

        assertEquals(2, product.getAvailable());
        Mockito.verify(productRepository).save(product);
        Mockito.verifyNoInteractions(notificationService);
    }

    @Test
    public void normalProductOutOfStockSendsDelayNotification() {
        Product product = new Product(null, 15, 0, "NORMAL", "USB Dongle", null, null, null);

        productService.processProduct(product);

        assertEquals(0, product.getAvailable());
        Mockito.verify(productRepository).save(product);
        Mockito.verify(notificationService).sendDelayNotification(15, "USB Dongle");
    }

    @Test
    public void seasonalProductInSeasonWithAvailableStockIsDecremented() {
        LocalDate today = LocalDate.now();
        Product product = new Product(null, 15, 3, "SEASONAL", "Watermelon", null, today.minusDays(1),
                today.plusDays(30));

        productService.processProduct(product);

        assertEquals(2, product.getAvailable());
        Mockito.verify(productRepository).save(product);
        Mockito.verifyNoInteractions(notificationService);
    }

    @Test
    public void seasonalProductOutOfStockAndRestockedWithinSeasonSendsDelayNotification() {
        LocalDate today = LocalDate.now();
        Product product = new Product(null, 15, 0, "SEASONAL", "Watermelon", null, today.minusDays(1),
                today.plusDays(30));

        productService.processProduct(product);

        assertEquals(0, product.getAvailable());
        Mockito.verify(productRepository).save(product);
        Mockito.verify(notificationService).sendDelayNotification(15, "Watermelon");
    }

    @Test
    public void seasonalProductOutOfStockAndRestockedAfterSeasonSendsOutOfStockNotification() {
        LocalDate today = LocalDate.now();
        Product product = new Product(null, 15, 0, "SEASONAL", "Grapes", null, today.minusDays(30),
                today.plusDays(1));

        productService.processProduct(product);

        assertEquals(0, product.getAvailable());
        Mockito.verify(productRepository).save(product);
        Mockito.verify(notificationService).sendOutOfStockNotification("Grapes");
    }

    @Test
    public void expirableProductWithAvailableStockBeforeExpiryIsDecremented() {
        Product product = new Product(null, 15, 3, "EXPIRABLE", "Butter", LocalDate.now().plusDays(5), null, null);

        productService.processProduct(product);

        assertEquals(2, product.getAvailable());
        Mockito.verify(productRepository).save(product);
        Mockito.verifyNoInteractions(notificationService);
    }

    @Test
    public void expiredProductSendsExpirationNotification() {
        LocalDate expiryDate = LocalDate.now().minusDays(1);
        Product product = new Product(null, 15, 3, "EXPIRABLE", "Milk", expiryDate, null, null);

        productService.processProduct(product);

        assertEquals(0, product.getAvailable());
        Mockito.verify(productRepository).save(product);
        Mockito.verify(notificationService).sendExpirationNotification("Milk", expiryDate);
    }
}
