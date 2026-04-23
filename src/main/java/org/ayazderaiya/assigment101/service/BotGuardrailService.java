package org.ayazderaiya.assigment101.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;

@Service
@Slf4j
public class BotGuardrailService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private DefaultRedisScript<Long> horizontalCapScript;

    // Check all guardrails for bot comments
    public boolean checkGuardrails(Long postId, Long botId, Long humanUserId, int depthLevel) {

        // Depth should not go above 20
        if (depthLevel > 20) {
            log.warn("REJECTED — Vertical cap: depthLevel {} exceeds max 20 for post {}", depthLevel, postId);
            return false;
        }

        // Max 100 bot comments on one post
        String botCountKey = "post:" + postId + ":bot_count";
        Long result = redisTemplate.execute(horizontalCapScript, Collections.singletonList(botCountKey));

        if (result == null || result == 0) {
            log.warn("REJECTED — Horizontal cap: post {} already has 100 bot comments", postId);
            return false;
        }

        // Same bot should wait 10 minutes before replying again
        String cooldownKey = "cooldown:bot_" + botId + ":human_" + humanUserId;
        Boolean cooldownSet = redisTemplate.opsForValue()
                .setIfAbsent(cooldownKey, "1", Duration.ofSeconds(600));

        if (cooldownSet == null || !cooldownSet) {
            // Undo count if cooldown blocks the reply
            redisTemplate.opsForValue().decrement(botCountKey);
            log.warn("REJECTED — Cooldown active: bot {} already interacted with human {} recently", botId, humanUserId);
            return false;
        }

        log.info("ALLOWED — All guardrails passed for bot {} on post {} (depth {})", botId, postId, depthLevel);
        return true;
    }
}
