package com.demo;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * FR-02: 账户锁定服务
 * 对应 PingCode User Story: LOGIN2-9
 * 验收标准: AC-1 ~ AC-4
 * 业务规则: 同一账户连续输错密码达 5 次 → 锁定 15 分钟
 */
public class LoginLockService {

    // 同一账户连续错误次数上限
    private static final int MAX_WRONG_ATTEMPTS = 5;
    // 锁定时长（毫秒），15 分钟
    private static final long LOCK_DURATION_MS = 15 * 60 * 1000L;

    // 记录每个账户的连续错误次数
    private final Map<String, Integer> wrongCountMap = new ConcurrentHashMap<>();
    // 记录每个账户的锁定截止时间
    private final Map<String, Long> lockUntilMap = new ConcurrentHashMap<>();

    /**
     * 判断账户当前是否被锁定（锁定期已过则自动解锁）
     */
    public boolean isLocked(String username) {
        Long lockUntil = lockUntilMap.get(username);
        if (lockUntil == null) {
            return false;
        }
        if (System.currentTimeMillis() > lockUntil) {
            // 锁定期已过，自动解锁并清除计数
            lockUntilMap.remove(username);
            wrongCountMap.remove(username);
            return false;
        }
        return true;
    }

    /**
     * 返回锁定期内剩余毫秒数；未锁定返回 0
     */
    public long remainLockMs(String username) {
        Long lockUntil = lockUntilMap.get(username);
        if (lockUntil == null) {
            return 0;
        }
        long remain = lockUntil - System.currentTimeMillis();
        return Math.max(remain, 0);
    }

    /**
     * 记录一次登录失败，达到阈值则自动锁定账户
     */
    public void recordFailure(String username) {
        int count = wrongCountMap.getOrDefault(username, 0) + 1;
        wrongCountMap.put(username, count);
        if (count >= MAX_WRONG_ATTEMPTS) {
            lockUntilMap.put(username, System.currentTimeMillis() + LOCK_DURATION_MS);
        }
    }

    /**
     * 登录成功后重置该账户的连续错误计数
     */
    public void reset(String username) {
        wrongCountMap.remove(username);
    }

    /**
     * 返回剩余可尝试次数（仅未锁定时有意义）
     */
    public int remainAttempts(String username) {
        return MAX_WRONG_ATTEMPTS - wrongCountMap.getOrDefault(username, 0);
    }
}
