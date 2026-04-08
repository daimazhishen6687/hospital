package com.hospital.hms.dao;

import org.apache.ibatis.annotations.Mapper;

import java.util.HashMap;
import java.util.Map;

//1234567

@Mapper
public interface DoctorDao {

    void updatePicture(Map map);
}
