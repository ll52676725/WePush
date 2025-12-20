package com.fangxuele.tool.push.interceptor;

import com.fangxuele.tool.push.domain.TUser;
import com.fangxuele.tool.push.util.UserHolder;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;

import java.sql.Connection;
import java.util.Properties;

/**
 * MyBatis拦截器，用于自动注入当前登录用户ID到SQL语句中
 * 实现数据隔离，确保用户只能访问自己的数据
 *
 * @author AI Assistant
 * @since 2024/8/20
 */
@Intercepts({
        @Signature(type = StatementHandler.class, method = "prepare", args = {Connection.class, Integer.class})
})
public class UserInterceptor implements Interceptor {

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        StatementHandler statementHandler = (StatementHandler) invocation.getTarget();
        MetaObject metaObject = SystemMetaObject.forObject(statementHandler);
        MappedStatement mappedStatement = (MappedStatement) metaObject.getValue("delegate.mappedStatement");

        // 获取SQL命令类型
        SqlCommandType sqlCommandType = mappedStatement.getSqlCommandType();

        // 获取当前登录用户
        TUser currentUser = UserHolder.getCurrentUser();
        if (currentUser == null) {
            // 未登录用户，不处理
            return invocation.proceed();
        }

        Integer userId = currentUser.getId();

        // 获取原始SQL
        BoundSql boundSql = statementHandler.getBoundSql();
        String originalSql = boundSql.getSql();

        // 根据SQL类型处理
        if (SqlCommandType.SELECT.equals(sqlCommandType)) {
            // 处理查询语句，添加user_id条件
            String modifiedSql = addUserIdCondition(originalSql, userId);
            metaObject.setValue("delegate.boundSql.sql", modifiedSql);
        } else if (SqlCommandType.UPDATE.equals(sqlCommandType) || SqlCommandType.DELETE.equals(sqlCommandType)) {
            // 处理更新和删除语句，添加user_id条件
            String modifiedSql = addUserIdCondition(originalSql, userId);
            metaObject.setValue("delegate.boundSql.sql", modifiedSql);
        } else if (SqlCommandType.INSERT.equals(sqlCommandType)) {
            // 处理插入语句，添加user_id字段
            String modifiedSql = addUserIdToInsert(originalSql, userId);
            metaObject.setValue("delegate.boundSql.sql", modifiedSql);
        }

        return invocation.proceed();
    }

    /**
     * 为查询、更新、删除语句添加user_id条件
     *
     * @param originalSql 原始SQL语句
     * @param userId      当前用户ID
     * @return 修改后的SQL语句
     */
    private String addUserIdCondition(String originalSql, Integer userId) {
        // 简单处理，实际应用中需要更复杂的SQL解析
        // 这里假设SQL语句没有已经包含user_id条件
        // 注意：这是一个简化实现，实际项目中建议使用SQL解析库
        if (originalSql.toLowerCase().contains("user_id")) {
            return originalSql;
        }

        if (originalSql.toLowerCase().contains("where")) {
            return originalSql.replaceFirst("(?i)where", "WHERE user_id = " + userId + " AND");
        } else {
            // 没有WHERE子句，添加WHERE user_id条件
            // 处理可能的ORDER BY、GROUP BY等
            if (originalSql.toLowerCase().contains("order by") || originalSql.toLowerCase().contains("group by") || originalSql.toLowerCase().contains("limit")) {
                int orderByIndex = originalSql.toLowerCase().indexOf("order by");
                int groupByIndex = originalSql.toLowerCase().indexOf("group by");
                int limitIndex = originalSql.toLowerCase().indexOf("limit");

                int insertIndex = originalSql.length();
                if (orderByIndex != -1) insertIndex = Math.min(insertIndex, orderByIndex);
                if (groupByIndex != -1) insertIndex = Math.min(insertIndex, groupByIndex);
                if (limitIndex != -1) insertIndex = Math.min(insertIndex, limitIndex);

                String part1 = originalSql.substring(0, insertIndex);
                String part2 = originalSql.substring(insertIndex);
                return part1 + " WHERE user_id = " + userId + " " + part2;
            } else {
                return originalSql + " WHERE user_id = " + userId;
            }
        }
    }

    /**
     * 为插入语句添加user_id字段
     *
     * @param originalSql 原始SQL语句
     * @param userId      当前用户ID
     * @return 修改后的SQL语句
     */
    private String addUserIdToInsert(String originalSql, Integer userId) {
        if (originalSql.toLowerCase().contains("user_id")) {
            return originalSql;
        }

        // 找到插入字段和值的位置
        int valuesIndex = originalSql.toLowerCase().indexOf("values");
        if (valuesIndex == -1) {
            return originalSql;
        }

        // 处理插入字段部分
        String fieldsPart = originalSql.substring(originalSql.indexOf("(") + 1, valuesIndex - 1);
        String valuesPart = originalSql.substring(valuesIndex + "values".length() + 1, originalSql.lastIndexOf(")"));

        // 添加user_id字段
        String newFieldsPart = fieldsPart + ", user_id";
        String newValuesPart = valuesPart + ", " + userId;

        // 重新构建SQL
        return originalSql.substring(0, originalSql.indexOf("(") + 1) +
                newFieldsPart +
                originalSql.substring(originalSql.indexOf(")", originalSql.indexOf("(") + 1), valuesIndex) +
                "VALUES (" + newValuesPart + ")";
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
        // 可以在这里设置拦截器的属性
    }
}
