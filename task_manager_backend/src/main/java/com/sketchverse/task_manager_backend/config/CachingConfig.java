package com.sketchverse.task_manager_backend.config;

import java.time.Duration;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

@Configuration
//turns on caching. Kept here (not on the main class) so test slices that don't load this config don't need a CacheManager
@EnableCaching
public class CachingConfig {
    //configuring to be part of redis caching
    @Bean
    public RedisCacheManager redisCacheManager(RedisConnectionFactory redisConnectionFactory)
    {
        //stores the class name inside the JSON so Redis can turn it back into the right type
        //(TaskResponseDTO, List<TaskResponseDTO>...). Only our own classes and java.util lists are allowed.
        GenericJacksonJsonRedisSerializer jsonSerializer = GenericJacksonJsonRedisSerializer.builder()
            .enableDefaultTyping(BasicPolymorphicTypeValidator.builder()
                .allowIfSubType("com.sketchverse.task_manager_backend.")
                .allowIfSubType("java.util.")
                .build())
            .build();

        RedisCacheConfiguration cacheConfig = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofMinutes(10))
            .disableCachingNullValues()
            .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(jsonSerializer));

        return RedisCacheManager.builder(redisConnectionFactory)
            .cacheDefaults(cacheConfig)
            .withCacheConfiguration("users", cacheConfig.entryTtl(Duration.ofMinutes(2)))
            .build();
    }

}
