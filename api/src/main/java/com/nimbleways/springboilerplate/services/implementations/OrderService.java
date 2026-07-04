package com.nimbleways.springboilerplate.services.implementations;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.exceptions.OrderNotFoundException;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import com.nimbleways.springboilerplate.repositories.ProductRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository,
            ProductService productService) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.productService = productService;
    }

    //Trans + Version control + Batch
    @Transactional
    public Long processOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                //orElse
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        order.getItems().forEach(productService::processProductWithoutSaving);
        productRepository.saveAll(order.getItems());
        return order.getId();
    }
}
