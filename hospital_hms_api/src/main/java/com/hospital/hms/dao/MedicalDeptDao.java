package com.hospital.hms.dao;

import org.apache.ibatis.annotations.Mapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mapper
public interface MedicalDeptDao {

    //分页查询接口
    List<HashMap<String, Object>> selectConditionByPage(Map<String, Object> param);

    //查询出满足条件的总记录数
    long selectConditionByPageCount(Map param);

    List<Map> selectDeptAndSub();
}
