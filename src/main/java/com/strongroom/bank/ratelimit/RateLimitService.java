package com.strongroom.bank.ratelimit;

import com.strongroom.bank.exception.BadRequestException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class RateLimitService {
    private final StringRedisTemplate stringRedisTemplate;

    private static final DefaultRedisScript<List> SCRIPT;

    public RateLimitService(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    private static final String LUA_SCRIPT = """
            local currentCount=redis.call('INCR',KEYS[1])
            if currentCount==1 then
                redis.call('EXPIRE',KEYS[1],ARGV[1])
            end
            local ttl=redis.call('TTL',KEYS[1])
            return {currentCount,ttl}
            """;

    static {
        SCRIPT = new DefaultRedisScript<>();
        SCRIPT.setScriptText(LUA_SCRIPT);
        SCRIPT.setResultType(List.class);
    }

    public RateLimitResult incrementAndGet(String key, long windowInSeconds) {
        if (!StringUtils.hasText(key) || windowInSeconds <= 0) {
            throw new BadRequestException("Invalid key or time");
        }
        List<?> result = stringRedisTemplate.execute(SCRIPT, List.of(key), String.valueOf(windowInSeconds));
        if (result == null || result.size() != 2) {
            throw new IllegalStateException("Unexpected response from redis rate-limit script");
        }
        long count = Long.valueOf(String.valueOf(result.get(0)));
        long ttlSeconds = Long.valueOf(String.valueOf(result.get(1)));
        return new RateLimitResult(count, ttlSeconds);
    }
}
