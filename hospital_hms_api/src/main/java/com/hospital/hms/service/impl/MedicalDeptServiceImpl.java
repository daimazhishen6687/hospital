package com.hospital.hms.service.impl;

import cn.hutool.core.map.MapUtil;
import com.hospital.common.utils.PageUtils;
import com.hospital.hms.dao.MedicalDeptDao;
import com.hospital.hms.service.MedicalDeptService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
public class MedicalDeptServiceImpl implements MedicalDeptService {
    @Autowired
    private MedicalDeptDao medicalDeptDao;

    @Override
    public PageUtils selectConditionByPage(Map param) {
        // 查询总记录数
        long count = medicalDeptDao.selectConditionByPageCount(param);

        // 如果没有数据，直接返回空的分页对象
        if (count == 0) {
            return new PageUtils(Collections.emptyList(), count,
                    MapUtil.getInt(param, "page"),
                    MapUtil.getInt(param, "length"));
        }

        // 查询分页数据
        List<HashMap<String, Object>> list = medicalDeptDao.selectConditionByPage(param);
        // 封装分页结果
        return new PageUtils(list, count,
                MapUtil.getInt(param, "page"),
                MapUtil.getInt(param, "length"));
    }

    @Override
    public  Map<String, List<Map>> selectDeptAndSub(){
        List<Map> list = medicalDeptDao.selectDeptAndSub();
        Map<String, List<Map>> result=new HashMap<>();
        for (Map<String, Object> param : list) {
            // 取字段（对应 SQL 的 AS）
            String deptName = (String) param.get("deptName");
            Integer subId = (Integer) param.get("subId");
            String subName = (String) param.get("subName");

            // 构建子结构
            Map<String, Object> subMap = new HashMap<>();
            subMap.put("subId", subId);
            subMap.put("subName", subName);

            // 分组 + 添加
            result.computeIfAbsent(deptName, k -> new ArrayList<>())
                    .add(subMap);

        }
        return result;
    }

}
