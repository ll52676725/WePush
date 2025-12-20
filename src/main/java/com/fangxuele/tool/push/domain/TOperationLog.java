package com.fangxuele.tool.push.domain;

import lombok.Data;

import java.util.Date;

/**
 * <pre>
 * 操作日志表
 * </pre>
 *
 * @author AI Assistant
 * @since 2024/8/20
 */
@Data
public class TOperationLog {
    /**
     * 主键
     */
    private Integer id;

    /**
     * 用户ID
     */
    private Integer userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 操作类型
     */
    private String operationType;

    /**
     * 操作描述
     */
    private String operationDesc;

    /**
     * 操作对象
     */
    private String operationTarget;

    /**
     * 操作结果
     */
    private String operationResult;

    /**
     * 创建时间
     */
    private Date createTime;
}
