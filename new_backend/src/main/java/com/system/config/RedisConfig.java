package com.system.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.PolymorphicTypeValidator;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule; // 引入 Java 8 时间模块
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // 1. 配置 ObjectMapper
        ObjectMapper objectMapper = new ObjectMapper();

        // 【核心修复】注册 Java 8 时间模块，支持 LocalDateTime, LocalDate 等
        objectMapper.registerModule(new JavaTimeModule());

        // 【优化】禁止将日期写为时间戳 (例如: 1710734400)，改为 ISO-8601 字符串 (例如: "2026-03-18T12:00:00")
        // 这样人类可读性更强，且避免时区问题
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // 指定要序列化的域（field, getter, setter 都可见）
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);

        // 配置多态类型处理 (解决泛型对象反序列化丢失类型的问题)
        // 注意：activateDefaultTyping 在新版 Jackson 中已过时，但为了兼容旧代码逻辑暂时保留
        // 如果项目升级 Jackson 到最新版且报错，可替换为 registerModule(new DefaultTypeResolverModule(...))
        PolymorphicTypeValidator validator = LaissezFaireSubTypeValidator.instance;
        objectMapper.activateDefaultTyping(validator, ObjectMapper.DefaultTyping.NON_FINAL, JsonTypeInfo.As.PROPERTY);

        // 2. 创建序列化器
        Jackson2JsonRedisSerializer<Object> jacksonSerializer = new Jackson2JsonRedisSerializer<>(objectMapper, Object.class);

        // 3. 设置 Key 和 Value 的序列化方式
        // Key 使用 String 序列化 (人类可读)
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());

        // Value 使用自定义配置的 Jackson 序列化器 (支持 LocalDateTime 和多态)
        template.setValueSerializer(jacksonSerializer);
        template.setHashValueSerializer(jacksonSerializer);

        template.afterPropertiesSet();
        return template;
    }
}