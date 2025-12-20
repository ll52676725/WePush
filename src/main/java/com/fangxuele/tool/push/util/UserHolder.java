package com.fangxuele.tool.push.util;

import com.fangxuele.tool.push.domain.TUser;

/**
 * <pre>
 * 用户会话管理类，用于保存当前登录用户信息
 * </pre>
 *
 * @author AI Assistant
 * @since 2024/8/20
 */
public class UserHolder {
    private static final ThreadLocal<TUser> currentUser = new ThreadLocal<>();

    /**
     * 设置当前用户
     *
     * @param user 当前登录用户
     */
    public static void setCurrentUser(TUser user) {
        currentUser.set(user);
    }

    /**
     * 获取当前用户
     *
     * @return 当前登录用户
     */
    public static TUser getCurrentUser() {
        return currentUser.get();
    }

    /**
     * 清除当前用户
     */
    public static void clearCurrentUser() {
        currentUser.remove();
    }

    /**
     * 检查用户是否已登录
     *
     * @return true-已登录，false-未登录
     */
    public static boolean isLoggedIn() {
        return getCurrentUser() != null;
    }
}
