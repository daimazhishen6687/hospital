package com.hospital.hms.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.hospital.hms.common.CommonResult;
import com.hospital.hms.controller.form.LoginForm;
import com.hospital.hms.controller.form.UpdateUserForm;
import com.hospital.hms.controller.form.UpdateUserPasswordForm;
import com.hospital.hms.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/user")
@Tag(name = "UserController", description = "用户管理接口")
@Slf4j
public class UserController {
    @Autowired
    private UserService userService;


    //@Valid :开启校验
    //@RequestBody：请求参数
    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public CommonResult userLogin(@Valid @RequestBody LoginForm form) {
        HashMap hashMap = JSONUtil.parse(form).toBean(HashMap.class);
        Integer userId = userService.userLogin(hashMap);
        //构建返回结果
        CommonResult result = CommonResult.ok();     //等价于  new CommonResult
        //登录成功或者失败的处理
        if (userId != null) {
            //登录成功，设置token，并返回给客户端
            StpUtil.login(userId);      //基于Sa-Token生成登录凭证并且会保存到redis
            //总共做了三步：1.生成token; 如：userId: 1001 → token: abc123
            //2.存到redis;
            //3.在redis中标记用户已登录
            String token = StpUtil.getTokenValue();
            String tokenName = StpUtil.getTokenName();

            //查询该用户的权限信息集合
            Set<String> permissions = userService.getUserPermissions(userId);

            // 将权限和 token 信息加入到返回结果中
            result.put("result", "登录成功");
            result.put("permissions", permissions);
            result.put("token", token);
            result.put("tokenName", tokenName);
            // 使用日志记录重要的操作
            log.info("User logged in: userId={}, token={}, tokenName={}", userId, token, tokenName);
        } else {
            result.put(CommonResult.RETURN_RESULT, "登录失败");
        }
        return result;
    }

    //必须登录才能退出，通过@SaCheckLogin注解检查当前用户是否登录过，如果没有登录的情况下是无法访问该接口。
    @GetMapping("/logout")
    @SaCheckLogin
    @Operation(summary = "退出登录")
    public CommonResult userLogout() {
        StpUtil.logout();  //删除reids中的Token信息
        return CommonResult.ok();
    }

    @PostMapping("/updatePassword")
    @SaCheckLogin
    @Operation(summary = "修改用户密码")
    public CommonResult updateUserPassword(@Valid @RequestBody UpdateUserPasswordForm form){
        //先拿数据
        Map param = BeanUtil.beanToMap(form);

        //获取当前用户登录的id，StpUtil由sa-token框架提供
        int userId = StpUtil.getLoginIdAsInt();
        //保存当前用户的id到map
        param.put("userId", userId);
        //调用service查询
        int rows = userService.updateUserPassword(param);
        return CommonResult.ok().put(CommonResult.RETURN_RESULT, rows);
    }


}
