package com.fangxuele.tool.push.util;

import com.fangxuele.tool.push.domain.TUser;

/**
 * 用户会话管理类
 * 用于存储当前登录用户信息
 *
 * @author <a href="https://github.com/rememberber">RememBerBer</a>
 * @since 2025/12/1
 */
public class UserSession {
    private static ThreadLocal<TUser> currentUser = new ThreadLocal<>();

    /**
     * 获取当前登录用户
     *
     * @return 当前登录用户
     */
    public static TUser getCurrentUser() {
        return currentUser.get();
    }

    /**
     * 设置当前登录用户
     *
     * @param user 当前登录用户
     */
    public static void setCurrentUser(TUser user) {
        currentUser.set(user);
    }

    /**
     * 清除当前登录用户
     */
    public static void clearCurrentUser() {
        currentUser.remove();
    }

    /**
     * 检查是否已登录
     *
     * @return 是否已登录
     */
    public static boolean isLoggedIn() {
        return currentUser.get() != null;
    }
}
