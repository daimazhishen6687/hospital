package com.hospital.hms.service;

import com.hospital.hms.dao.UserDao;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public interface UserService{
    Integer userLogin(HashMap map);

    Set<String> getUserPermissions(int userId);

    int updateUserPassword(Map param);
}
