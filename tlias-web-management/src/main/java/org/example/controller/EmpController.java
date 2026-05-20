package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Mapper;
import org.example.mapper.EmpMapper;
import org.example.pojo.Emp;
import org.example.pojo.EmpQueryParam;
import org.example.pojo.PageResult;
import org.example.pojo.Result;
import org.example.service.EmpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/emps")
public class EmpController {
    @Autowired
    private EmpService empService;
    @GetMapping
    public Result page(EmpQueryParam empQueryParam){
        log .info("查询员工信息，参数：{}",empQueryParam);
        PageResult<Emp> pageResult = empService.page(empQueryParam);
        //log.info("查询员工信息，参数：page={},pageSize={},name={},gender={},begin={},end={}",page,pageSize,name,gender,begin,end);
        //PageResult<Emp> pageResult = empService.page(page,pageSize,name,gender,begin,end);
        return Result.success(pageResult);
    }

    @PostMapping
    public Result save(@RequestBody Emp emp){
        log.info("保存员工信息，参数：{}",emp);
        empService.save(emp);
        return Result.success();
    }

    @DeleteMapping
    public Result delete(@RequestParam List<Integer> ids){
        log.info("删除员工信息，参数：{}", ids);
        empService.delete(ids);
        return Result.success();

    }

    @GetMapping("/{id}")
    public Result getInfo(@PathVariable Integer id){
        log.info("查询员工信息，参数：{}", id);
        Emp emp =empService.getInfo(id);
        return Result.success(emp);
    }

    @GetMapping("/list")
    public Result listAll(){
        log.info("查询全部员工信息");
        List<Emp> empList = empService.findAll();
        return Result.success(empList);
    }

    @PutMapping
    public Result update(@RequestBody Emp emp){
        log.info("修改员工信息，参数：{}", emp);
        empService.update(emp);
        return Result.success();
    }


}
