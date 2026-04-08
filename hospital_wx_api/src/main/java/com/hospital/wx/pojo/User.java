package com.hospital.wx.pojo;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户信息表
 */
@Data
public class User implements Serializable {
    private Integer id;
    private String username;
    private String password;
    private String name;
    private String sex;
    private String tel;
    private String email;
    private Integer deptId;
    private String job;
    private Integer refId;
    private Byte status;
    private String createTime;

}