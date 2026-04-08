package com.hospital.hms.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.MD5;
import com.hospital.hms.dao.UserDao;
import com.hospital.hms.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Service
public class UserServiceImpl implements UserService {

    // 定义常量，用于截取 MD5 加密结果中的前缀和后缀部分
    private static final int PREFIX_LENGTH = 6;  // 从MD5哈希中获取的前缀长度
    private static final int SUFFIX_LENGTH = 3;  // 从MD5哈希中获取的后缀长度

    @Autowired
    private UserDao userDao;

    @Override
    public Integer userLogin(HashMap map){
        // 从map中提取用户名和密码
        String username = (String) map.get("username");  // 获取用户名
        String password = (String) map.get("password");  // 获取密码

        // 使用自定义方法对密码进行加密处理
        password = encryptPassword(username, password);

        // 将加密后的密码重新放入map中
        map.put("password", password);

        // 调用 userDao 的登录方法，执行数据库操作并返回结果
        return userDao.selectUserIdByUsernameAndPassword(map);
    }

    @Override
    public Set<String> getUserPermissions(int userId){
        return userDao.selectPermissionsByUserId(userId);
    }

    @Override
    public int updateUserPassword(Map map) {

        Integer userId = (Integer) map.get("userId");
        // 1️⃣ 查询用户名（加密需要）
        String username = userDao.selectUsernameById(userId);
        // 2️⃣ 获取前端传的密码
        String newPassword = (String) map.get("newPassword");
        String oldPassword = (String) map.get("oldPassword");
        // 3️⃣ 加密
        String newPwdEncrypt = encryptPassword(username, newPassword);
        String oldPwdEncrypt = encryptPassword(username, oldPassword);
        // 4️⃣ 放回map
        map.put("newPassword", newPwdEncrypt);
        map.put("oldPassword", oldPwdEncrypt);
        // 5️⃣ 执行更新
        return userDao.updateUserPassword(map);
    }

    public static void main(String[] args) { //68943c12b127b7d5b22750b32d0e89f7
        UserServiceImpl u = new UserServiceImpl();
        System.out.println(u.encryptPassword("zhangsan", "123456"));
    }

    // 提取出密码加密的逻辑
    private String encryptPassword(String username, String password) {
        // 创建MD5实例来进行加密
        MD5 md5 = MD5.create();
        // 使用MD5对用户名进行加密生成哈希字符串
        String temp = md5.digestHex(username);
        // 从MD5结果中提取出前缀部分（前6个字符）
        String tempStart = StrUtil.subWithLength(temp, 0, PREFIX_LENGTH);
        // 从MD5结果中提取出后缀部分（最后3个字符）
        String tempEnd = StrUtil.subSuf(temp, temp.length() - SUFFIX_LENGTH);
        // 将前缀、密码和后缀拼接起来，并对拼接结果进行MD5加密
        return md5.digestHex(tempStart + password + tempEnd);
    }

}
