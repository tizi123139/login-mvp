package com.demo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * LoginService 单元测试
 * 对应 PingCode 测试用例: TC-001 ~ TC-004
 * 对应验收标准: AC-1 ~ AC-4
 */
class LoginServiceTest {

    private final LoginService service = new LoginService();

    /**
     * TC-001 / AC-1: 输入正确的用户名和密码 → 返回非空 Token 字符串
     */
    @Test
    void testValidLogin() {
        String token = service.login("admin", "password123");
        assertNotNull(token);
        assertTrue(token.startsWith("TOKEN-"));
    }

    /**
     * TC-002 / AC-2: 正确用户名 + 错误密码 → 返回 null
     */
    @Test
    void testWrongPassword() {
        assertNull(service.login("admin", "wrongpass"));
    }

    /**
     * TC-003 / AC-3: 用户名或密码为空（null 或 ""）→ 返回 null
     */
    @Test
    void testEmptyInputs() {
        // 用户名为空字符串
        assertNull(service.login("", "password123"));
        // 密码为空字符串
        assertNull(service.login("admin", ""));
        // 用户名和密码都为 null
        assertNull(service.login(null, null));
    }

    /**
     * TC-004 / AC-4: 用户名不存在 → 返回 null
     */
    @Test
    void testUserNotFound() {
        assertNull(service.login("unknown_user", "password123"));
    }
}
