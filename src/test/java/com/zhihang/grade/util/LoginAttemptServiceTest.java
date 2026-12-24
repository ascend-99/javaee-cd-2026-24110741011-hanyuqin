package com.zhihang.grade.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginAttemptServiceTest {

    @BeforeEach
    void clear() {
        LoginAttemptService.clear();
    }

    @Test
    void blocksAfterFiveFailuresForSameKey() {
        String key = "127.0.0.1|teacher";
        for (int i = 0; i < 4; i++) {
            LoginAttemptService.recordFailure(key);
        }
        assertFalse(LoginAttemptService.isBlocked(key));
        LoginAttemptService.recordFailure(key);
        assertTrue(LoginAttemptService.isBlocked(key));
        assertFalse(LoginAttemptService.isBlocked("127.0.0.1|other"));
    }

    @Test
    void resetClearsFailureCount() {
        String key = "127.0.0.1|student";
        LoginAttemptService.recordFailure(key);
        LoginAttemptService.recordFailure(key);
        LoginAttemptService.reset(key);
        LoginAttemptService.recordFailure(key);
        assertFalse(LoginAttemptService.isBlocked(key));
    }

    @Test
    void fourFailuresThenSuccessfulLoginClearsCounter() {
        String key = "127.0.0.1|student";
        for (int i = 0; i < 4; i++) {
            LoginAttemptService.recordFailure(key);
        }
        assertFalse(LoginAttemptService.isBlocked(key));
        // 成功登录后 LoginServlet 调用 reset，四次失败不应继续累计
        LoginAttemptService.reset(key);
        for (int i = 0; i < 4; i++) {
            LoginAttemptService.recordFailure(key);
        }
        assertFalse(LoginAttemptService.isBlocked(key));
        LoginAttemptService.recordFailure(key);
        assertTrue(LoginAttemptService.isBlocked(key));
    }

    @Test
    void sameUsernameOnDifferentIpIsCountedIndependently() {
        String fromLab = "10.0.0.1|student";
        String fromDorm = "10.0.0.2|student";
        for (int i = 0; i < 5; i++) {
            LoginAttemptService.recordFailure(fromLab);
        }
        assertTrue(LoginAttemptService.isBlocked(fromLab));
        assertFalse(LoginAttemptService.isBlocked(fromDorm));
        assertFalse(LoginAttemptService.isBlocked("10.0.0.1|other"));
    }
}
