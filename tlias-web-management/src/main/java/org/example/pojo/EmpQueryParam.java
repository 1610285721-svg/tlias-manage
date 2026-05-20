package org.example.pojo;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class EmpQueryParam {
    // 页码，默认值为1（第一页）
    private Integer page = 1;
    // 每页展示记录数，默认值为10
    private Integer pageSize = 10;
    // 姓名模糊查询条件
    private String name;
    // 性别筛选条件：1=男，2=女
    private Integer gender;
    // 入职开始日期（格式：yyyy-MM-dd）
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate begin;
    // 入职结束日期（格式：yyyy-MM-dd）
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate end;
}
