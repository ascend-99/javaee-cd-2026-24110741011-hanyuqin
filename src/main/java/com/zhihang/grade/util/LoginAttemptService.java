package com.zhihang.grade.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 简单的登录失败节流：同一 IP + 账号在 10 分钟内连续失败 5 次后锁定 5 分钟。
 * 仅用于课程设计环境的轻量防护，不替代专业网关/风控。
 */
public final class LoginAttemptService {

    private static final int MAX_FAILURES = 5;
    private static final long WINDOW_MILLIS = 10 * 60 * 1000L;
    private static final long LOCK_MILLIS = 5 * 60 * 1000L;
    private static final Map<String, Attempt> ATTEMPTS = new ConcurrentHashMap<>();

    private LoginAttemptService() {
    }

    public static synchronized boolean isBlocked(String key) {
        Attempt attempt = ATTEMPTS.get(key);
        if (attempt == null) {
            return false;
        }
        long now = System.currentTimeMillis();
        if (attempt.lockedUntil > now) {
            return true;
        }
        if (now - attempt.firstFailureAt > WINDOW_MILLIS) {
            ATTEMPTS.remove(key);
        }
        return false;
    }

    public static synchronized void recordFailure(String key) {
        long now = System.currentTimeMillis();
        Attempt attempt = ATTEMPTS.get(key);
        if (attempt == null || now - attempt.firstFailureAt > WINDOW_MILLIS) {
            attempt = new Attempt(now);
            ATTEMPTS.put(key, attempt);
        }
        attempt.failures++;
        if (attempt.failures >= MAX_FAILURES) {
            attempt.lockedUntil = now + LOCK_MILLIS;
        }
    }

    public static synchronized void reset(String key) {
        ATTEMPTS.remove(key);
    }

    public static synchronized void clear() {
        ATTEMPTS.clear();
    }

    private static final class Attempt {
        private final long firstFailureAt;
        private int failures;
        private long lockedUntil;

        private Attempt(long firstFailureAt) {
            this.firstFailureAt = firstFailureAt;
        }
    }
}
