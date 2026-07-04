package com.nimbleways.springboilerplate.services.implementations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.exceptions.OrderNotFoundException;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@UnitTest
public class OrderServiceUnitTests {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private ProductService productService;
    @InjectMocks
    private OrderService orderService;

    @Test
    public void processOrderProcessesProductsAndSavesThemInBatch() {
        Product product = new Product(null, 15, 3, "NORMAL", "USB Cable", LocalDate.now().plusDays(1), null, null);
        Order order = new Order(1L, Set.of(product));

        Mockito.when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));

        Long orderId = orderService.processOrder(order.getId());

        assertEquals(order.getId(), orderId);
        Mockito.verify(productService).processProductWithoutSaving(product);
        Mockito.verify(productRepository).saveAll(order.getItems());
    }

    @Test
    public void processOrderThrowsOrderNotFoundExceptionWhenOrderDoesNotExist() {
        Long orderId = 999L;

        Mockito.when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> orderService.processOrder(orderId));
        Mockito.verifyNoInteractions(productService);
        Mockito.verifyNoInteractions(productRepository);
    }
}
