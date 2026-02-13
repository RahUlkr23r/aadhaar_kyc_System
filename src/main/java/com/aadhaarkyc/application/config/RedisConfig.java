// package com.aadhaarkyc.application.config;

// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.data.redis.connection.RedisConnectionFactory;
// import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
// import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
// import org.springframework.data.redis.core.RedisTemplate;
// import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
// import org.springframework.data.redis.serializer.StringRedisSerializer;

// @Configuration
// public class RedisConfig {

//     @Value("${spring.data.redis.host:localhost}")
//     private String redisHost;

//     @Value("${spring.data.redis.port:6379}")
//     private int redisPort;

//     @Value("${spring.data.redis.password:#{null}}")
//     private String redisPassword;

//     @Value("${spring.data.redis.database:0}")
//     private int redisDatabase;

//     @Value("${spring.data.redis.timeout:2000ms}")
//     private String timeout;

//     @Bean
//     public RedisConnectionFactory redisConnectionFactory() {
//         RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
//         config.setHostName(redisHost);
//         config.setPort(redisPort);
//         config.setDatabase(redisDatabase);
        
//         if (redisPassword != null && !redisPassword.isEmpty()) {
//             config.setPassword(redisPassword);
//         }
        
//         LettuceConnectionFactory factory = new LettuceConnectionFactory(config);
        
//         // Convert timeout string to milliseconds
//         long timeoutMs = parseTimeout(timeout);
//         factory.setTimeout(timeoutMs);
        
//         return factory;
//     }

//     private long parseTimeout(String timeout) {
//         if (timeout == null) return 2000; // default 2 seconds
        
//         timeout = timeout.trim().toLowerCase();
//         try {
//             if (timeout.endsWith("ms")) {
//                 return Long.parseLong(timeout.substring(0, timeout.length() - 2));
//             } else if (timeout.endsWith("s")) {
//                 return Long.parseLong(timeout.substring(0, timeout.length() - 1)) * 1000;
//             } else {
//                 return Long.parseLong(timeout);
//             }
//         } catch (NumberFormatException e) {
//             return 2000; // default 2 seconds
//         }
//     }

//     @Bean
//     public RedisTemplate<String, Object> redisTemplate() {
//         RedisTemplate<String, Object> template = new RedisTemplate<>();
//         template.setConnectionFactory(redisConnectionFactory());
        
//         // Use String serializer for keys
//         template.setKeySerializer(new StringRedisSerializer());
//         template.setHashKeySerializer(new StringRedisSerializer());
        
//         // Use Jackson serializer for values
//         GenericJackson2JsonRedisSerializer jacksonSerializer = 
//                 new GenericJackson2JsonRedisSerializer();
//         template.setValueSerializer(jacksonSerializer);
//         template.setHashValueSerializer(jacksonSerializer);
        
//         template.setEnableTransactionSupport(true);
//         template.afterPropertiesSet();
//         return template;
//     }

//     @Bean
//     public RedisTemplate<String, String> stringRedisTemplate() {
//         RedisTemplate<String, String> template = new RedisTemplate<>();
//         template.setConnectionFactory(redisConnectionFactory());
//         template.setKeySerializer(new StringRedisSerializer());
//         template.setValueSerializer(new StringRedisSerializer());
//         template.setHashKeySerializer(new StringRedisSerializer());
//         template.setHashValueSerializer(new StringRedisSerializer());
//         return template;
//     }
// }