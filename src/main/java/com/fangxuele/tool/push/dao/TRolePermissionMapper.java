package com.fangxuele.tool.push.dao;

import com.fangxuele.tool.push.domain.TRolePermission;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TRolePermissionMapper {
    int deleteByPrimaryKey(Integer id);

    int insert(TRolePermission record);

    int insertSelective(TRolePermission record);

    TRolePermission selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(TRolePermission record);

    int updateByPrimaryKey(TRolePermission record);

    List<Integer> selectPermissionIdsByRoleId(@Param("roleId") Integer roleId);
}
