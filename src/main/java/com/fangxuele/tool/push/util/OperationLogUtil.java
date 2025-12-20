package com.fangxuele.tool.push.util;

import com.fangxuele.tool.push.App;
import com.fangxuele.tool.push.dao.TOperationLogMapper;
import com.fangxuele.tool.push.domain.TOperationLog;
import com.fangxuele.tool.push.domain.TUser;

/**
 * <pre>
 * 操作日志工具类，用于记录用户操作
 * </pre>
 *
 * @author AI Assistant
 * @since 2024/8/20
 */
public class OperationLogUtil {

    /**
     * 记录操作日志
     *
     * @param operationType   操作类型
     * @param operationDesc   操作描述
     * @param operationTarget 操作对象
     * @param operationResult 操作结果
     */
    public static void record(String operationType, String operationDesc, String operationTarget, String operationResult) {
        TUser currentUser = UserHolder.getCurrentUser();
        if (currentUser == null) {
            return; // 未登录用户不记录日志
        }

        TOperationLog log = new TOperationLog();
        log.setUserId(currentUser.getId());
        log.setUsername(currentUser.getUsername());
        log.setOperationType(operationType);
        log.setOperationDesc(operationDesc);
        log.setOperationTarget(operationTarget);
        log.setOperationResult(operationResult);

        TOperationLogMapper logMapper = App.sqlSession.getMapper(TOperationLogMapper.class);
        logMapper.insert(log);
        App.sqlSession.commit();
    }

    /**
     * 记录成功操作
     *
     * @param operationType   操作类型
     * @param operationDesc   操作描述
     * @param operationTarget 操作对象
     */
    public static void recordSuccess(String operationType, String operationDesc, String operationTarget) {
        record(operationType, operationDesc, operationTarget, "成功");
    }

    /**
     * 记录失败操作
     *
     * @param operationType   操作类型
     * @param operationDesc   操作描述
     * @param operationTarget 操作对象
     */
    public static void recordFailure(String operationType, String operationDesc, String operationTarget) {
        record(operationType, operationDesc, operationTarget, "失败");
    }
}
