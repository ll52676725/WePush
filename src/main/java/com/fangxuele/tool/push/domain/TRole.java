package com.fangxuele.tool.push.domain;

import lombok.Data;

import java.util.Date;

/**
 * <pre>
 * 角色表
 * </pre>
 *
 * @author AI Assistant
 * @since 2024/8/20
 */
@Data
public class TRole {
    /**
     * 主键
     */
    private Integer id;

    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 角色描述
     */
    private String roleDesc;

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
