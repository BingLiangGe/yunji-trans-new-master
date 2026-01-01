package com.yunji.common.base;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class BaseManager {
	@Autowired
	public RedisTemplate redisTemplate;
	@Autowired
	protected StringRedisTemplate stringRedisTemplate;

	public void setValue(String key, Object obj, Integer expire, TimeUnit timeUnit) {

		redisTemplate.opsForValue().set(key, obj, expire, timeUnit);
	}

	public void setValue(String key, Object obj) {

		redisTemplate.opsForValue().set(key, obj);
	}

	public Object getValue(String key) {
		return redisTemplate.opsForValue().get(key);
	}
}
