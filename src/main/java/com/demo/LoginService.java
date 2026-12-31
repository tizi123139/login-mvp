package com.demo;

/**
 * 用户登录验证服务（MVP 极简实现）
 * 对应 PingCode User Story: LOGIN2-1
 * 验收标准: AC-1 ~ AC-4
 */
public class LoginService {

    // 模拟数据库中预置的合法凭证
    private static final String VALID_USER = "admin";
    private static final String VALID_PASS = "password123";

    // FR-03: Token 有效期
    // 不勾选"记住我"：2 小时
    private static final long TOKEN_SHORT_MS = 2 * 60 * 60 * 1000L;
    // 勾选"记住我"：7 天
    private static final long TOKEN_LONG_MS = 7L * 24 * 60 * 60 * 1000L;

    // FR-02: 账户锁定服务
    private final LoginLockService lockService = new LoginLockService();

    /**
     * 用户登录验证（默认不勾选"记住我"）
     *
     * @param username 用户名
     * @param password 密码
     * @return 登录成功返回非空 Token 字符串；失败返回 null
     */
    public String login(String username, String password) {
        return login(username, password, false);
    }

    /**
     * 用户登录验证（FR-03 扩展：支持"记住我"）
     *
     * @param username   用户名
     * @param password   密码
     * @param rememberMe 是否勾选"记住我"
     * @return 登录成功返回非空 Token 字符串（含有效期标识）；失败返回 null
     */
    public String login(String username, String password, boolean rememberMe) {
        // AC-3: 用户名或密码为空（null 或 ""）返回 null
        if (username == null || username.isEmpty()
                || password == null || password.isEmpty()) {
            return null;
        }

        // FR-02/AC-3: 锁定期内即使输入正确密码也拒绝登录
        if (lockService.isLocked(username)) {
            return null;
        }

        // AC-1: 正确的用户名和密码返回 Token
        if (VALID_USER.equals(username) && VALID_PASS.equals(password)) {
            lockService.reset(username); // 登录成功后重置连续错误计数
            // FR-03: 根据"记住我"决定 Token 有效期，并在返回值中携带 TTL 标识便于测试断言
            long ttl = rememberMe ? TOKEN_LONG_MS : TOKEN_SHORT_MS;
            return "TOKEN-" + System.currentTimeMillis()
                    + "-TTL-" + (rememberMe ? "7d" : "2h");
        }

        // AC-2: 正确用户名 + 错误密码返回 null
        // AC-4: 用户名不存在返回 null
        // FR-02: 记录一次登录失败，达到 5 次则锁定账户
        lockService.recordFailure(username);
        return null;
    }

    /**
     * 暴露账户锁定服务，供测试用例查询锁定状态与剩余时间
     */
    public LoginLockService getLockService() {
        return lockService;
    }
}
