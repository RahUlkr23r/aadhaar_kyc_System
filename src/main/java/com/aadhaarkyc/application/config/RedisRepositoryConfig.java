// package com.aadhaarkyc.application.config;


// import org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.data.redis.repository.configuration.EnableRedisRepositories;

// @Configuration
// @EnableRedisRepositories(
//     basePackages = "com.aadhaarkyc.application.repository.redis",
//     considerNestedRepositories = false
// )
// public class RedisRepositoryConfig extends RedisRepositoriesAutoConfiguration {
//     // This explicitly tells Spring to only scan Redis repositories in this package
// }