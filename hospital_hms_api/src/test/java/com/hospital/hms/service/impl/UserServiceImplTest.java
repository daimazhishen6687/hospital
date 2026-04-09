package com.hospital.hms.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.MD5;
import com.hospital.hms.dao.UserDao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("用户服务(UserServiceImpl)单元测试")
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserDao userDao;

    @InjectMocks
    private UserServiceImpl userService;

    @Nested
    @DisplayName("userLogin 登录测试")
    class UserLoginTest {

        @Test
        @DisplayName("登录 - 成功：应对密码加密并调用DAO")
        void testUserLogin_Success_ShouldEncryptPasswordAndCallDao() {
            // Given
            HashMap<String, Object> map = new HashMap<>();
            map.put("username", "zhangsan");
            map.put("password", "123456");

            when(userDao.selectUserIdByUsernameAndPassword(any(HashMap.class))).thenReturn(1001);

            // When
            Integer userId = userService.userLogin(map);

            // Then
            assertNotNull(userId);
            assertEquals(1001, userId);

            ArgumentCaptor<HashMap> captor = ArgumentCaptor.forClass(HashMap.class);
            verify(userDao, times(1)).selectUserIdByUsernameAndPassword(captor.capture());

            HashMap sent = captor.getValue();
            assertEquals("zhangsan", sent.get("username"));
            assertEquals(encryptPasswordForTest("zhangsan", "123456"), sent.get("password"));

            // 同时也会修改原map（当前实现就是就地替换）
            assertEquals(encryptPasswordForTest("zhangsan", "123456"), map.get("password"));
        }

        @Test
        @DisplayName("登录 - 账号或密码错误：DAO返回null")
        void testUserLogin_DaoReturnsNull() {
            // Given
            HashMap<String, Object> map = new HashMap<>();
            map.put("username", "zhangsan");
            map.put("password", "wrong");
            when(userDao.selectUserIdByUsernameAndPassword(any(HashMap.class))).thenReturn(null);

            // When
            Integer userId = userService.userLogin(map);

            // Then
            assertNull(userId);
            verify(userDao, times(1)).selectUserIdByUsernameAndPassword(any(HashMap.class));
        }

        @Test
        @DisplayName("登录 - map为null：抛出空指针异常")
        void testUserLogin_MapIsNull_ThrowNpe() {
            // Given
            HashMap map = null;

            // When & Then
            assertThrows(NullPointerException.class, () -> userService.userLogin(map));
            verifyNoInteractions(userDao);
        }

        @Test
        @DisplayName("登录 - username缺失：抛出空指针异常")
        void testUserLogin_UsernameMissing_ThrowNpe() {
            // Given
            HashMap<String, Object> map = new HashMap<>();
            map.put("password", "123456");

            // When & Then
            assertThrows(NullPointerException.class, () -> userService.userLogin(map));
            verifyNoInteractions(userDao);
        }

        @Test
        @DisplayName("登录 - password缺失：抛出空指针异常")
        void testUserLogin_PasswordMissing_ThrowNpe() {
            // Given
            HashMap<String, Object> map = new HashMap<>();
            map.put("username", "zhangsan");

            // When & Then
            assertThrows(NullPointerException.class, () -> userService.userLogin(map));
            verifyNoInteractions(userDao);
        }
    }

    private static String encryptPasswordForTest(String username, String password) {
        MD5 md5 = MD5.create();
        String temp = md5.digestHex(username);
        String tempStart = StrUtil.subWithLength(temp, 0, 6);
        String tempEnd = StrUtil.subSuf(temp, temp.length() - 3);
        return md5.digestHex(tempStart + password + tempEnd);
    }
}

