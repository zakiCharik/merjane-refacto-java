package com.nimbleways.springboilerplate.services.implementations;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final NotificationService notificationService;

    public ProductService(ProductRepository productRepository, NotificationService notificationService) {
        this.productRepository = productRepository;
        this.notificationService = notificationService;
    }

    public void processProduct(Product product) {
        processProduct(product, true);
    }

    public void processProductWithoutSaving(Product product) {
        processProduct(product, false);
    }

    //main entry point
    private void processProduct(Product product, boolean saveImmediately) {
        ProductType productType = ProductType.from(product.getType());
        if (productType == null) {
            return;
        }
        switch (productType) {
            case NORMAL:
                handleNormalProduct(product, saveImmediately);
                break;
            case SEASONAL:
                processSeasonalProduct(product, saveImmediately);
                break;
            case EXPIRABLE:
                processExpirableProduct(product, saveImmediately);
                break;
        }
    }

    public void notifyDelay(int leadTime, Product p) {
        notifyDelay(leadTime, p, true);
    }

    private void notifyDelay(int leadTime, Product p, boolean saveImmediately) {
        p.setLeadTime(leadTime);
        saveProduct(p, saveImmediately);
        notificationService.sendDelayNotification(leadTime, p.getName());
    }

    private void handleNormalProduct(Product product, boolean saveImmediately) {
        if (product.getAvailable() > 0) {
            decrementAvailable(product, saveImmediately);
        } else if (product.getLeadTime() > 0) {
            notifyDelay(product.getLeadTime(), product, saveImmediately);
        }
    }

    private void processSeasonalProduct(Product p, boolean saveImmediately) {
        LocalDate today = LocalDate.now();
        if (today.isAfter(p.getSeasonStartDate()) && today.isBefore(p.getSeasonEndDate()) && p.getAvailable() > 0) {
            decrementAvailable(p, saveImmediately);
        } else {
            handleSeasonalProduct(p, saveImmediately);
        }
    }

    public void handleSeasonalProduct(Product p) {
        handleSeasonalProduct(p, true);
    }

    private void handleSeasonalProduct(Product p, boolean saveImmediately) {
        LocalDate today = LocalDate.now();
        if (today.plusDays(p.getLeadTime()).isAfter(p.getSeasonEndDate())) {
            notificationService.sendOutOfStockNotification(p.getName());
            p.setAvailable(0);
            saveProduct(p, saveImmediately);
        } else if (p.getSeasonStartDate().isAfter(today)) {
            notificationService.sendOutOfStockNotification(p.getName());
            saveProduct(p, saveImmediately);
        } else {
            notifyDelay(p.getLeadTime(), p, saveImmediately);
        }
    }

    private void processExpirableProduct(Product p, boolean saveImmediately) {
        if (p.getAvailable() > 0 && p.getExpiryDate().isAfter(LocalDate.now())) {
            decrementAvailable(p, saveImmediately);
        } else {
            handleExpiredProduct(p, saveImmediately);
        }
    }

    public void handleExpiredProduct(Product p) {
        handleExpiredProduct(p, true);
    }

    private void handleExpiredProduct(Product p, boolean saveImmediately) {
        notificationService.sendExpirationNotification(p.getName(), p.getExpiryDate());
        p.setAvailable(0);
        saveProduct(p, saveImmediately);
    }

    private void decrementAvailable(Product product, boolean saveImmediately) {
        product.setAvailable(product.getAvailable() - 1);
        saveProduct(product, saveImmediately);
    }

    private void saveProduct(Product product, boolean saveImmediately) {
        if (saveImmediately) {
            productRepository.save(product);
        }
    }



    //can be moved later when need to be shared with other calss
    private enum ProductType {
        NORMAL("NORMAL"),
        SEASONAL("SEASONAL"),
        EXPIRABLE("EXPIRABLE");

        private final String value;

        ProductType(String value) {
            this.value = value;
        }

        private static ProductType from(String value) {
            for (ProductType productType : values()) {
                if (productType.value.equals(value)) {
                    return productType;
                }
            }
            return null;
        }
    }
}
