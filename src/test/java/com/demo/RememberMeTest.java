package com.demo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * FR-03: 记住登录状态（Token 有效期）测试
 * 对应 PingCode User Story: LOGIN2-11
 * 测试用例: TC-008 ~ TC-009
 */
class RememberMeTest {

    /**
     * TC-008 / AC-1: 登录时勾选"记住我" → Token 有效期为 7 天
     */
    @Test
    void testRememberMeExtendsTokenTtl() {
        LoginService service = new LoginService();
        String token = service.login("admin", "password123", true);
        assertNotNull(token);
        assertTrue(token.startsWith("TOKEN-"));
        // 勾选记住我 → TTL 标识为 7d
        assertTrue(token.endsWith("-TTL-7d"));
    }

    /**
     * TC-009 / AC-2: 登录时不勾选"记住我" → Token 有效期为 2 小时
     */
    @Test
    void testNoRememberMeShortTtl() {
        LoginService service = new LoginService();
        String token = service.login("admin", "password123", false);
        assertNotNull(token);
        assertTrue(token.startsWith("TOKEN-"));
        // 不勾选 → TTL 标识为 2h
        assertTrue(token.endsWith("-TTL-2h"));
    }

    /**
     * 兼容验证：原有单参数 login() 默认不勾选记住我
     */
    @Test
    void testDefaultLoginUsesShortTtl() {
        LoginService service = new LoginService();
        String token = service.login("admin", "password123");
        assertNotNull(token);
        assertTrue(token.endsWith("-TTL-2h"));
    }
}
