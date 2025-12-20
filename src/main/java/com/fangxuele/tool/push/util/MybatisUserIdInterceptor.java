package com.fangxuele.tool.push.util;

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
 * @author <a href="https://github.com/rememberber">RememBerBer</a>
 * @since 2025/12/1
 */
@Intercepts({
        @Signature(type = StatementHandler.class, method = "prepare", args = {Connection.class, Integer.class})
})
public class MybatisUserIdInterceptor implements Interceptor {

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        StatementHandler statementHandler = (StatementHandler) invocation.getTarget();
        MetaObject metaStatementHandler = SystemMetaObject.forObject(statementHandler);

        // 分离代理对象链
        while (metaStatementHandler.hasGetter("h")) {
            Object object = metaStatementHandler.getValue("h");
            metaStatementHandler = SystemMetaObject.forObject(object);
        }
        while (metaStatementHandler.hasGetter("target")) {
            Object object = metaStatementHandler.getValue("target");
            metaStatementHandler = SystemMetaObject.forObject(object);
        }

        MappedStatement mappedStatement = (MappedStatement) metaStatementHandler.getValue("delegate.mappedStatement");
        SqlCommandType sqlCommandType = mappedStatement.getSqlCommandType();
        BoundSql boundSql = (BoundSql) metaStatementHandler.getValue("delegate.boundSql");
        String originalSql = boundSql.getSql();

        // 获取当前登录用户
        com.fangxuele.tool.push.domain.TUser currentUser = UserSession.getCurrentUser();

        // 只对查询语句进行拦截（可以根据需要扩展到其他类型）
        if (currentUser != null && SqlCommandType.SELECT.equals(sqlCommandType)) {
            // 需要进行用户隔离的数据表
            String[] tablesNeedIsolation = {
                    "t_msg_kefu", "t_msg_kefu_priority", "t_msg_ma_template", "t_msg_mp_template",
                    "t_msg_sms", "t_push_history", "t_wx_account", "t_msg_mail", "t_wx_cp_app",
                    "t_msg_wx_cp", "t_msg_http", "t_msg_ding", "t_ding_app", "t_msg_wx_uniform",
                    "t_msg_ma_subscribe", "t_msg_mp_subscribe", "t_template_data", "t_wx_mp_user"
            };

            // 检查SQL是否涉及需要隔离的表
            for (String table : tablesNeedIsolation) {
                if (originalSql.toLowerCase().contains(table)) {
                    // 简单处理：在SQL语句末尾添加WHERE条件
                    // 注意：这里需要处理已经有WHERE子句的情况
                    String newSql;
                    if (originalSql.toLowerCase().contains("where")) {
                        newSql = originalSql + " AND user_id = " + currentUser.getId();
                    } else {
                        newSql = originalSql + " WHERE user_id = " + currentUser.getId();
                    }
                    
                    // 更新SQL语句
                    metaStatementHandler.setValue("delegate.boundSql.sql", newSql);
                    break;
                }
            }
        }

        return invocation.proceed();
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
