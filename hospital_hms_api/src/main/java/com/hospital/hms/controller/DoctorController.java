package com.hospital.hms.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import com.hospital.common.utils.CommonResult;
import com.hospital.hms.pojo.Doctor;
import com.hospital.hms.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/doctor")
@Tag(name = "DoctorController", description = "医生管理接口")
@Slf4j
public class DoctorController {
    @Autowired
    private DoctorService doctorService;

    @PostMapping("/updatePhoto")
    @SaCheckLogin
    @SaCheckPermission(value={"ROOT","DOCTOR:UPDATE"},mode = SaMode.OR)
    @Operation(summary = "照片上传")
    public CommonResult updatePhoto(MultipartFile file, Integer doctorId){
        doctorService.updatePicture(file,doctorId);
        return CommonResult.ok();
    }
}
