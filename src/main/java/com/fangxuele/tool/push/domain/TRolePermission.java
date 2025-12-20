package com.fangxuele.tool.push.domain;

import lombok.Data;

import java.util.Date;

/**
 * <pre>
 * 角色权限关联表
 * </pre>
 *
 * @author AI Assistant
 * @since 2024/8/20
 */
@Data
public class TRolePermission {
    /**
     * 主键
     */
    private Integer id;

    /**
     * 角色ID
     */
    private Integer roleId;

    /**
     * 权限ID
     */
    private Integer permissionId;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 用户ID
     */
    private Integer userId;

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }
}
