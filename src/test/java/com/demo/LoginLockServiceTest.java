package com.demo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * FR-02: 账户锁定逻辑测试
 * 对应 PingCode User Story: LOGIN2-9
 * 测试用例: TC-005 ~ TC-007
 */
class LoginLockServiceTest {

    /**
     * TC-005 / AC-1: 连续输错 4 次不锁定，第 5 次用正确密码仍能登录
     */
    @Test
    void testNotLockedBeforeThreshold() {
        LoginService service = new LoginService();
        // 连续错 4 次
        for (int i = 0; i < 4; i++) {
            assertNull(service.login("admin", "wrong"));
        }
        // 错 4 次后不应锁定，剩余尝试次数应为 1
        assertFalse(service.getLockService().isLocked("admin"));
        assertEquals(1, service.getLockService().remainAttempts("admin"));
        // 第 5 次用正确密码能登录成功
        assertNotNull(service.login("admin", "password123"));
    }

    /**
     * TC-006 / AC-2: 连续输错第 5 次 → 账户锁定
     */
    @Test
    void testLockedAfterFiveWrongAttempts() {
        LoginService service = new LoginService();
        // 连续错 5 次
        for (int i = 0; i < 5; i++) {
            assertNull(service.login("admin", "wrong"));
        }
        // 第 5 次错后应被锁定
        assertTrue(service.getLockService().isLocked("admin"));
        // 且剩余锁定时间 > 0（约 15 分钟）
        assertTrue(service.getLockService().remainLockMs("admin") > 0);
        assertTrue(service.getLockService().remainLockMs("admin") <= 15 * 60 * 1000L);
    }

    /**
     * TC-007 / AC-3: 锁定期内即使输入正确密码也拒绝登录
     */
    @Test
    void testLockedRejectsEvenWithCorrectPassword() {
        LoginService service = new LoginService();
        // 先制造 5 次错误进入锁定状态
        for (int i = 0; i < 5; i++) {
            service.login("admin", "wrong");
        }
        // 锁定期内输入正确密码，仍应返回 null
        assertNull(service.login("admin", "password123"));
        // 且仍有剩余锁定时间
        assertTrue(service.getLockService().remainLockMs("admin") > 0);
    }
}
