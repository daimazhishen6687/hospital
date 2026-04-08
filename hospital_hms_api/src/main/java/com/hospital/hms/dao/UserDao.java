package com.hospital.hms.dao;

import org.apache.ibatis.annotations.Mapper;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Mapper
public interface UserDao {

    Integer selectUserIdByUsernameAndPassword(HashMap map);


    Set<String> selectPermissionsByUserId(int userId);

    int updateUserPassword(Map map);

    // 新增：根据ID查用户名（用于加密）
    String selectUsernameById(int userId);
}
