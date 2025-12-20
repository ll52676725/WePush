package com.fangxuele.tool.push.util;

import cn.hutool.crypto.digest.DigestUtil;
import com.fangxuele.tool.push.App;
import com.fangxuele.tool.push.dao.TUserMapper;
import com.fangxuele.tool.push.domain.TUser;

/**
 * 用户服务类
 * 处理用户登录、注册等业务逻辑
 *
 * @author <a href="https://github.com/rememberber">RememBerBer</a>
 * @since 2025/12/1
 */
public class UserService {
    private static TUserMapper userMapper = App.sqlSession.getMapper(TUserMapper.class);

    /**
     * 用户登录
     *
     * @param username 用户名
     * @param password 密码
     * @return 登录成功返回用户对象，失败返回null
     */
    public static TUser login(String username, String password) {
        TUser user = userMapper.selectByUsername(username);
        if (user != null && user.getPassword().equals(DigestUtil.md5Hex(password))) {
            UserSession.setCurrentUser(user);
            return user;
        }
        return null;
    }

    /**
     * 用户登出
     */
    public static void logout() {
        UserSession.clearCurrentUser();
    }

    /**
     * 检查用户名是否存在
     *
     * @param username 用户名
     * @return 是否存在
     */
    public static boolean isUsernameExists(String username) {
        return userMapper.selectByUsername(username) != null;
    }

    /**
     * 添加用户
     *
     * @param user 用户对象
     * @return 添加成功返回true，失败返回false
     */
    public static boolean addUser(TUser user) {
        if (isUsernameExists(user.getUsername())) {
            return false;
        }
        user.setPassword(DigestUtil.md5Hex(user.getPassword()));
        return userMapper.insertSelective(user) > 0;
    }

    /**
     * 更新用户
     *
     * @param user 用户对象
     * @return 更新成功返回true，失败返回false
     */
    public static boolean updateUser(TUser user) {
        return userMapper.updateByPrimaryKeySelective(user) > 0;
    }

    /**
     * 删除用户
     *
     * @param userId 用户ID
     * @return 删除成功返回true，失败返回false
     */
    public static boolean deleteUser(Integer userId) {
        return userMapper.deleteByPrimaryKey(userId) > 0;
    }
}
