package com.shop.order.redis;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.Optional;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Redis-backed idempotency: the client sends an Idempotency-Key per checkout attempt.
 *  - result key  : the saved response, kept 24h, returned again on retries
 *  - lock key    : SETNX with 30s TTL, stops two parallel requests with the same key
 */
@Component
public class IdempotencyStore {

  private static final Duration LOCK_TTL = Duration.ofSeconds(30);
  private static final Duration RESULT_TTL = Duration.ofHours(24);

  private final StringRedisTemplate redis;
  private final ObjectMapper json;

  public IdempotencyStore(StringRedisTemplate redis, ObjectMapper json) {
    this.redis = redis;
    this.json = json;
  }

  private static String base(String user, String key) {
    return "idem:order:" + user + ":" + key;
  }

  public Optional<OrderView> find(String user, String key) {
    String value = redis.opsForValue().get(base(user, key));
    if (value == null) return Optional.empty();
    try {
      return Optional.of(json.readValue(value, OrderView.class));
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Corrupt idempotency record", e);
    }
  }

  public boolean tryLock(String user, String key) {
    return Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(base(user, key) + ":lock", "1", LOCK_TTL));
  }

  public void save(String user, String key, OrderView view) {
    try {
      redis.opsForValue().set(base(user, key), json.writeValueAsString(view), RESULT_TTL);
    } catch (JsonProcessingException e) {
      throw new IllegalStateException(e);
    }
    release(user, key);
  }

  public void release(String user, String key) {
    redis.delete(base(user, key) + ":lock");
  }
}
