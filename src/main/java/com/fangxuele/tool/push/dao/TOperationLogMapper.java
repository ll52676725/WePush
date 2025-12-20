package com.fangxuele.tool.push.dao;

import com.fangxuele.tool.push.domain.TOperationLog;

import java.util.List;

public interface TOperationLogMapper {
    int deleteByPrimaryKey(Integer id);

    int insert(TOperationLog record);

    int insertSelective(TOperationLog record);

    TOperationLog selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(TOperationLog record);

    int updateByPrimaryKey(TOperationLog record);

    List<TOperationLog> selectAll();
}