package com.hospital.hms.service;

import com.hospital.common.utils.PageUtils;

import java.util.List;
import java.util.Map;

public interface MedicalDeptService {
    public PageUtils selectConditionByPage(Map param);

    public  Map<String, List<Map>> selectDeptAndSub();
}
