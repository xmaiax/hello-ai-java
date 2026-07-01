package com.github.xmaiax.ai.configuration;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import redis.embedded.RedisServer;

@Slf4j @Configuration public class RedisConfiguration {

  public static final int REDIS_PORT = 6379;

  private RedisServer redisServer;

  public RedisConfiguration(
      @Value("${redis.embedded:false}") final Boolean isEmbedded,
      @Value("${redis.port:" + REDIS_PORT + "}") final Integer port) {
    if(isEmbedded) {
      log.info("Starting embedded Redis...");
      try {
        this.redisServer = new RedisServer(port);
        redisServer.start();
      }
      catch(final IOException ioExcp) {
        final IllegalStateException excp = new IllegalStateException(
          String.format("Failed to start Redis on port '%d'.", port), ioExcp);
        log.error(excp.getMessage(), excp);
        throw excp;
      }
      log.info("Embedded Redis started in port '{}'.", port);
    }
    else this.redisServer = null;
  }

  @PreDestroy public void shutdownEmbeddedRedis() throws IOException {
    if(this.redisServer != null) {
      log.info("Shutting down Redis...");
      this.redisServer.stop();
    }
  }

  @Bean public RedisTemplate<String, Object> redisTemplate(
      @Value("${redis.port:" + REDIS_PORT + "}") final Integer port) {
    final RedisStandaloneConfiguration redisStandaloneConfiguration = new RedisStandaloneConfiguration();
    redisStandaloneConfiguration.setPort(port);
    final RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
    final JedisConnectionFactory connectionFactory = new JedisConnectionFactory(redisStandaloneConfiguration);
    connectionFactory.afterPropertiesSet();
    redisTemplate.setConnectionFactory(connectionFactory);
    redisTemplate.setKeySerializer(new StringRedisSerializer());
    redisTemplate.setValueSerializer(new GenericJackson2JsonRedisSerializer());
    redisTemplate.afterPropertiesSet();
    return redisTemplate;
  }

}
