package com.example.repository.impl;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.ExistsRequest;
import co.elastic.clients.json.JsonData;
import com.example.entity.Product;
import com.example.repository.ProductRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;


import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ProductRepositoryImpl implements ProductRepository {

    private final ElasticsearchClient client;
    private static final String INDEX_NAME = "products";

    public ProductRepositoryImpl(ElasticsearchClient client) {
        this.client = client;
    }
    
    // 初始化时检查并创建索引
    @PostConstruct
    public void init() {
        try {
            // 测试Elasticsearch连接
            testConnection();
            
            // 检查索引是否存在
            ExistsRequest existsRequest = ExistsRequest.of(e -> e.index(INDEX_NAME));
            boolean exists = client.indices().exists(existsRequest).value();
            
            if (!exists) {
                createIndex();
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize product repository: Elasticsearch connection error", e);
        }
    }
    
    // 测试Elasticsearch连接
    private void testConnection() throws IOException {
        try {
            // 执行简单的ping操作测试连接
            client.info();
        } catch (Exception e) {
            throw new IOException("Cannot connect to Elasticsearch. Please ensure Elasticsearch is running at " + 
                                "https://localhost:9200 with username 'elastic' and the correct password", e);
        }
    }
    
    // 创建索引方法
    private void createIndex() throws IOException {
        CreateIndexRequest request = CreateIndexRequest.of(c -> c
                .index(INDEX_NAME)
                .mappings(m -> m
                        .properties("id", p -> p.keyword(k -> k))
                        .properties("name", p -> p.text(t -> t))
                        .properties("category", p -> p.text(t -> t))
                        .properties("price", p -> p.double_(d -> d))
                        .properties("stock", p -> p.integer(i -> i))
                        .properties("description", p -> p.text(t -> t))
                        .properties("createTime", p -> p.date(d -> d.format("yyyy-MM-dd HH:mm:ss")))
                        .properties("status", p -> p.boolean_(b -> b))
                )
        );

        client.indices().create(request);
    }

    @Override
    public Product save(Product product) {
        try {
            // 如果没有ID，生成一个新的
            if (product.getId() == null) {
                product.setId(UUID.randomUUID().toString());
            }
            
            // 设置创建时间
            if (product.getCreateTime() == null) {
                product.setCreateTime(LocalDateTime.now());
            }

            // 索引文档
            IndexRequest<Product> request = IndexRequest.of(i -> i
                    .index(INDEX_NAME)
                    .id(product.getId())
                    .document(product)
            );
            
            client.index(request);
            return product;
        } catch (IOException e) {
            throw new RuntimeException("Error saving product", e);
        }
    }

    @Override
    public Optional<Product> findById(String id) {
        try {
            GetRequest request = GetRequest.of(g -> g
                    .index(INDEX_NAME)
                    .id(id)
            );
            
            GetResponse<Product> response = client.get(request, Product.class);
            if (response.found()) {
                return Optional.ofNullable(response.source());
            } else {
                return Optional.empty();
            }
        } catch (IOException e) {
            throw new RuntimeException("Error finding product by id", e);
        }
    }

    @Override
    public List<Product> findAll() {
        try {
            SearchRequest request = SearchRequest.of(s -> s
                    .index(INDEX_NAME)
                    .size(1000) // 限制返回数量
            );
            
            SearchResponse<Product> response = client.search(request, Product.class);
            return response.hits().hits().stream()
                    .map(Hit::source)
                    .toList();
        } catch (IOException e) {
            throw new RuntimeException("Error finding all products", e);
        }
    }

    @Override
    public List<Product> findByName(String name) {
        try {
            SearchRequest request = SearchRequest.of(s -> s
                    .index(INDEX_NAME)
                    .query(q -> q
                            .match(m -> m
                                    .field("name")
                                    .query(name)
                            )
                    )
            );
            
            SearchResponse<Product> response = client.search(request, Product.class);
            return response.hits().hits().stream()
                    .map(Hit::source)
                    .toList();
        } catch (IOException e) {
            throw new RuntimeException("Error finding products by name", e);
        }
    }

    @Override
    public List<Product> findByCategory(String category) {
        try {
            SearchRequest request = SearchRequest.of(s -> s
                    .index(INDEX_NAME)
                    .query(q -> q
                            .match(m -> m
                                    .field("category")
                                    .query(category)
                            )
                    )
            );
            
            SearchResponse<Product> response = client.search(request, Product.class);
            return response.hits().hits().stream()
                    .map(Hit::source)
                    .toList();
        } catch (IOException e) {
            throw new RuntimeException("Error finding products by category", e);
        }
    }

    @Override
    public List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice) {
        try {
            SearchRequest request = SearchRequest.of(s -> s
                    .index(INDEX_NAME)
                    .query(q -> q
                            .range(r -> r
                                    .field("price")
                                    .gte(JsonData.of(minPrice.doubleValue()))
                                    .lte(JsonData.of(maxPrice.doubleValue()))
                            )
                    )
            );
            
            SearchResponse<Product> response = client.search(request, Product.class);
            return response.hits().hits().stream()
                    .map(Hit::source)
                    .toList();
        } catch (IOException e) {
            throw new RuntimeException("Error finding products by price range", e);
        }
    }

    @Override
    public List<Product> findByStatus(Boolean status) {
        try {
            SearchRequest request = SearchRequest.of(s -> s
                    .index(INDEX_NAME)
                    .query(q -> q
                            .term(t -> t
                                    .field("status")
                                    .value(status)
                            )
                    )
            );
            
            SearchResponse<Product> response = client.search(request, Product.class);
            return response.hits().hits().stream()
                    .map(Hit::source)
                    .toList();
        } catch (IOException e) {
            throw new RuntimeException("Error finding products by status", e);
        }
    }

    @Override
    public void deleteById(String id) {
        try {
            DeleteRequest request = DeleteRequest.of(d -> d
                    .index(INDEX_NAME)
                    .id(id)
            );
            
            client.delete(request);
        } catch (IOException e) {
            throw new RuntimeException("Error deleting product by id", e);
        }
    }
}