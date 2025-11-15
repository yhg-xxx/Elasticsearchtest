package com.example.repository;

import com.example.entity.Product;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository {

    // 保存产品
    Product save(Product product);
    
    // 根据ID查找
    Optional<Product> findById(String id);
    
    // 查找所有
    List<Product> findAll();

    // 根据名称搜索
    List<Product> findByName(String name);

    // 根据类别搜索
    List<Product> findByCategory(String category);

    // 根据价格范围搜索
    List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

    // 根据状态搜索
    List<Product> findByStatus(Boolean status);
    
    // 根据ID删除
    void deleteById(String id);
}