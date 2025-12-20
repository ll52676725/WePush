package com.fangxuele.tool.push.domain;

import lombok.Data;

import java.util.Date;

/**
 * <pre>
 * 权限表
 * </pre>
 *
 * @author AI Assistant
 * @since 2024/8/20
 */
@Data
public class TPermission {
    /**
     * 主键
     */
    private Integer id;

    /**
     * 权限名称
     */
    private String permissionName;

    /**
     * 权限标识
     */
    private String permissionKey;

    /**
     * 权限描述
     */
    private String permissionDesc;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 修改时间
     */
    private Date modifiedTime;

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
