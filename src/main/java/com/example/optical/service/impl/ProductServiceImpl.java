package com.example.optical.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.optical.entity.Product;
import com.example.optical.mapper.ProductMapper;
import com.example.optical.service.ProductService;
import com.example.optical.utils.RedisUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    private final RedisUtil redisUtil;

    @Value("${optical.redis.cache-expire-seconds:300}")
    private long cacheExpireSeconds;

    @Override
    public Product getProductWithCache(Long productId) {
        String key = "product:detail:" + productId;
        Product cached = redisUtil.get(key, Product.class);
        if (cached != null) {
            return cached;
        }
        Product product = getById(productId);
        if (product != null) {
            redisUtil.set(key, product, cacheExpireSeconds * 2);
        }
        return product;
    }

    @Override
    public List<Product> search(String keyword, String category, String brand) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .orderByDesc(Product::getProductId);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Product::getProductName, keyword)
                    .or()
                    .like(Product::getProductCode, keyword));
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(Product::getCategory, category);
        }
        if (StringUtils.hasText(brand)) {
            wrapper.like(Product::getBrand, brand);
        }
        return list(wrapper);
    }

    @Override
    public void saveProduct(Product product) {
        long exists = count(new LambdaQueryWrapper<Product>().eq(Product::getProductCode, product.getProductCode()));
        if (exists > 0) {
            throw new IllegalArgumentException("商品编码已存在");
        }
        product.setStatus("ACTIVE");
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        save(product);
        redisUtil.delete("product:list");
    }

    @Override
    public void updateProduct(Product product) {
        long exists = count(new LambdaQueryWrapper<Product>()
                .eq(Product::getProductCode, product.getProductCode())
                .ne(Product::getProductId, product.getProductId()));
        if (exists > 0) {
            throw new IllegalArgumentException("商品编码已存在");
        }
        product.setUpdateTime(LocalDateTime.now());
        updateById(product);
        clearProductCache(product.getProductId());
    }

    @Override
    public void disableProduct(Long productId) {
        Product product = getById(productId);
        if (product == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        product.setStatus("DISABLED");
        product.setUpdateTime(LocalDateTime.now());
        updateById(product);
        clearProductCache(productId);
    }

    @Override
    public void clearProductCache(Long productId) {
        redisUtil.delete("product:detail:" + productId);
        redisUtil.delete("product:list");
    }
}
