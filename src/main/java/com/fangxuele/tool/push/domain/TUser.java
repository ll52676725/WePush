package com.fangxuele.tool.push.domain;

import lombok.Data;

import java.util.Date;

/**
 * <pre>
 * 用户表
 * </pre>
 *
 * @author AI Assistant
 * @since 2024/8/20
 */
@Data
public class TUser {
    /**
     * 主键
     */
    private Integer id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 角色ID
     */
    private Integer roleId;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 修改时间
     */
    private Date modifiedTime;
}
