package org.ayazderaiya.assigment101.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@Slf4j
public class NotificationService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    // Send now if possible, otherwise keep it in queue
    public void notify(Long userId, String message) {
        String notifSentKey = "notif_sent:" + userId;
        String pendingKey = "user:" + userId + ":pending_notifs";

        Boolean isFirstNotification = redisTemplate.opsForValue()
                .setIfAbsent(notifSentKey, "1", Duration.ofMinutes(15));

        if (isFirstNotification != null && isFirstNotification) {
            log.info("Push notification sent to user {}: {}", userId, message);
        } else {
            redisTemplate.opsForList().rightPush(pendingKey, message);
            log.debug("Notification queued for user {}: {}", userId, message);
        }
    }
}
