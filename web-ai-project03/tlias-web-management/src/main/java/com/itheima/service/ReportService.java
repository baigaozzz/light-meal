package com.itheima.service;

import com.itheima.pojo.ClazzOption;
import com.itheima.pojo.JobOption;

import java.util.List;
import java.util.Map;

public interface ReportService {
    //统计员工职位人数
    JobOption getEmpJobData();

    List<Map<String, Object>> getEmpGenderData();

    List<Map> getStudentDegreeData();

    ClazzOption getStudentCountData();
}
