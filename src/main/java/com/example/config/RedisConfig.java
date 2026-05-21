package com.example.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;


/**
 * Redis 配置类
 */
@Configuration
public class RedisConfig {

    /**
     * *
     * 自定义 RedisTemplate
     * 默认序列化规则 = JDK序列化（乱码）
     * 替换为：Key=String序列化, Value=JSON序列化
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        // 设置连接工厂
        template.setConnectionFactory(factory);

        // 1. 创建JSON序列化器
        Jackson2JsonRedisSerializer<Object> jacksonSerializer = new Jackson2JsonRedisSerializer<>(Object.class);
        ObjectMapper om = new ObjectMapper();
        // 设置序列化可见性
        om.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        // 启用默认类型（解决反序列化对象丢失类型问题）
        om.activateDefaultTyping(om.getPolymorphicTypeValidator(), ObjectMapper.DefaultTyping.NON_FINAL);
        jacksonSerializer.setObjectMapper(om);

        // 2. String 序列化器（专门序列化key）
        StringRedisSerializer stringSerializer = new StringRedisSerializer();

        // ====================== 配置序列化规则 ======================
        // key 采用 String 序列化
        template.setKeySerializer(stringSerializer);
        // value 采用 JSON 序列化
        template.setValueSerializer(jacksonSerializer);
        // hash 的 key 采用 String 序列化
        template.setHashKeySerializer(stringSerializer);
        // hash 的 value 采用 JSON 序列化
        template.setHashValueSerializer(jacksonSerializer);

        // 加载属性
        template.afterPropertiesSet();
        return template;
    }

}
