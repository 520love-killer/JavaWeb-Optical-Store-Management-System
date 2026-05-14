package com.example.optical.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.optical.entity.Product;

import java.util.List;

public interface ProductService extends IService<Product> {

    Product getProductWithCache(Long productId);

    List<Product> search(String keyword, String category, String brand);

    void saveProduct(Product product);

    void updateProduct(Product product);

    void disableProduct(Long productId);

    void clearProductCache(Long productId);
}
