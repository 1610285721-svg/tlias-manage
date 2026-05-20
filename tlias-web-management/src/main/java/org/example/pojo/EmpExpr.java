package org.example.pojo;

import lombok.Data;

import java.time.LocalDate;

@Data
public class EmpExpr {
    // ID，主键
    private Integer id;

    // 员工ID（关联员工表的主键）
    private Integer empId;

    // 开始时间
    private LocalDate begin;

    // 结束时间
    private LocalDate end;

    // 公司名称
    private String company;

    // 职位
    private String job;
}