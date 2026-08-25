package com.jibin.stockmate.config

import org.springframework.context.annotation.Configuration
import org.springframework.data.mongodb.config.EnableMongoAuditing

// Enables @CreatedDate / @LastModifiedDate on the domain documents (User, Category, Product, StockTransaction).
@Configuration
@EnableMongoAuditing
class MongoConfig
