package com.dpardo.strike.repository;

import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

public class RedisClient {

    private static RedisClient instance;
    private final JedisPool jedisPool;

    private RedisClient() {
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxTotal(10);
        poolConfig.setMaxIdle(5);
        poolConfig.setMinIdle(1);
        poolConfig.setTestOnBorrow(true);

        this.jedisPool = new JedisPool(poolConfig, "127.0.0.1", 6379);
    }

    public static synchronized RedisClient getInstance() {
        if (instance == null) {
            instance = new RedisClient();
        }
        return instance;
    }

    public JedisPool getPool() {
        return jedisPool;
    }
}