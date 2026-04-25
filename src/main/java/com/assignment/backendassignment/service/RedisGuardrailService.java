package com.assignment.backendassignment.service;

import com.assignment.backendassignment.exception.TooManyRequestsException;

import java.time.Duration;
import java.util.List;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service

@RequiredArgsConstructor
@Slf4j

public class RedisGuardrailService   {

    private static final int MAX_BOT_COMMENTS_PER_POST = 100;
    private static final long BOT_HUMAN_COOLDOWN_MINUTES = 10;
    private static final long NOTIFICATION_COOLDOWN_MINUTES = 15;
    private static final String PENDING_NOTIFICATION_USERS_KEY = "pending_notif_users";

    private final StringRedisTemplate stringRedisTemplate;

    public long addBotReplyScore(Long postId) {
        return addScore(postId, 1);
    }

    public long addHumanCommentScore(Long postId)
    {
        return addScore(postId, 50);
    }

    public long addLikeScore(Long postId){
        return addScore(postId, 20);
    }

    public void reserveBotReplySlot(Long postId)
    
    {
        String botCountKey = getBotCountKey(postId);
        Long botCount = stringRedisTemplate.opsForValue().increment(botCountKey);

        if (botCount != null && botCount > MAX_BOT_COMMENTS_PER_POST) {
            stringRedisTemplate.opsForValue().decrement(botCountKey);
            throw new TooManyRequestsException("Too many bot replies on this post");
        }
    }

    public void startBotCooldown(Long botId , Long userId)
    {
        String cooldownKey = getBotHumanCooldownKey(botId, userId);
        Boolean exists = stringRedisTemplate.hasKey(cooldownKey);

        if (Boolean.TRUE.equals(exists)) {
            throw new TooManyRequestsException("Bot is still in cooldown for this user");
        }

        stringRedisTemplate.opsForValue().set(cooldownKey, "active", Duration.ofMinutes(BOT_HUMAN_COOLDOWN_MINUTES));
    }

    public void sendNotification(Long userId , String message)
    {
        String notificationCooldownKey = getNotificationCooldownKey(userId);
        String pendingListKey = getPendingNotificationListKey(userId);

        Boolean cooldownExists = stringRedisTemplate.hasKey(notificationCooldownKey);

        if (Boolean.TRUE.equals(cooldownExists)) {
            // If we already sent one recently, keep this in Redis and pick it up later.
            stringRedisTemplate.opsForList().rightPush(pendingListKey, message);
            stringRedisTemplate.opsForSet().add(PENDING_NOTIFICATION_USERS_KEY, String.valueOf(userId));
            return;
        }

        log.info("Notification sent to user {}: {}", userId, message);
        stringRedisTemplate.opsForValue().set(notificationCooldownKey, "active",
                Duration.ofMinutes(NOTIFICATION_COOLDOWN_MINUTES));
    }

    @Scheduled(fixedRate = 300000)
    public void processPendingNotifications( )
    
    {
        Set<String> userIds = stringRedisTemplate.opsForSet().members(PENDING_NOTIFICATION_USERS_KEY);

        if (userIds == null || userIds.isEmpty()) {
            return;
        }

        // Every few minutes we log what got queued and clear it out.
        for (String userId : userIds)  {
            String pendingListKey = getPendingNotificationListKey(Long.valueOf(userId));
            Long listSize = stringRedisTemplate.opsForList().size(pendingListKey);

            if (listSize == null || listSize == 0) {
                stringRedisTemplate.opsForSet().remove(PENDING_NOTIFICATION_USERS_KEY, userId);
                continue;
            }

            List<String> notifications = stringRedisTemplate.opsForList().range(pendingListKey, 0, -1);
            log.info("User {} had {} queued notifications: {}",
                    userId, listSize, notifications);

            stringRedisTemplate.delete(pendingListKey);
            stringRedisTemplate.opsForSet().remove(PENDING_NOTIFICATION_USERS_KEY, userId);
        }
    }

    private long addScore(Long postId , int score){
        Long value = stringRedisTemplate.opsForValue().increment(getViralityKey(postId), score);
        return value == null ? 0L : value;
    }

    private String getViralityKey(Long postId)  {
        return "post:" + postId + ":virality_score";
    }

    private String getBotCountKey(Long postId){
        return "post:" + postId + ":bot_count";
    }

    private String getBotHumanCooldownKey(Long botId , Long userId)
    {
        return "cooldown:bot_" + botId + ":human_" + userId;
    }

    private String getNotificationCooldownKey(Long userId){
        return "user:" + userId + ":notification_cooldown";
    }

    private String getPendingNotificationListKey(Long userId)
    {
        return "user:" + userId + ":pending_notifs";
    }
}
