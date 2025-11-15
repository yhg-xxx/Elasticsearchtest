package com.example.service;

import com.example.entity.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductService {

    // 保存产品
    Product save(Product product);

    // 根据ID查找产品
    Optional<Product> findById(String id);

    // 查找所有产品
    List<Product> findAll();

    // 根据名称搜索产品
    List<Product> searchByName(String name);

    // 根据类别搜索产品
    List<Product> searchByCategory(String category);

    // 根据价格范围搜索产品
    List<Product> searchByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);

    // 根据状态搜索产品
    List<Product> searchByStatus(Boolean status);

    // 删除产品
    void deleteById(String id);
}