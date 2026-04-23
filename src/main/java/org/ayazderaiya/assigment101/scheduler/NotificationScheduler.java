package org.ayazderaiya.assigment101.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@Slf4j
public class NotificationScheduler {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    // Check queued notifications every 5 minutes
    @Scheduled(fixedRate = 300000)
    public void processPendingNotifications() {
        log.info("Notification scheduler running...");

        Set<String> pendingKeys = scanForKeys("user:*:pending_notifs");

        if (pendingKeys.isEmpty()) {
            log.info("No pending notifications found.");
            return;
        }

        for (String key : pendingKeys) {
            // Get user id from the Redis key
            String userId = key.split(":")[1];

            // Read all pending messages
            List<String> messages = new ArrayList<>();
            String message;
            while ((message = redisTemplate.opsForList().leftPop(key)) != null) {
                messages.add(message);
            }

            if (!messages.isEmpty()) {
                String firstInteractor = messages.get(0);
                int othersCount = messages.size() - 1;

                if (othersCount > 0) {
                    log.info("{} and {} others interacted with your posts (User {})",
                            firstInteractor, othersCount, userId);
                } else {
                    log.info("{} interacted with your posts (User {})",
                            firstInteractor, userId);
                }
            }
        }

        log.info("Notification scheduler completed.");
    }

    // Use SCAN to find matching keys
    private Set<String> scanForKeys(String pattern) {
        return redisTemplate.execute((RedisCallback<Set<String>>) connection -> {
            Set<String> keys = new HashSet<>();
            ScanOptions options = ScanOptions.scanOptions()
                    .match(pattern)
                    .count(100)
                    .build();

            Cursor<byte[]> cursor = connection.scan(options);
            while (cursor.hasNext()) {
                keys.add(new String(cursor.next(), StandardCharsets.UTF_8));
            }
            return keys;
        });
    }
}
