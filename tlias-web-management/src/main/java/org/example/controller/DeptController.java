package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Delete;
import org.example.pojo.Dept;
import org.example.pojo.Result;
import org.example.service.DeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@Slf4j
@RestController
public class DeptController {

    //自动注入deptService对象
    @Autowired
    private DeptService deptService;
    @GetMapping("/depts")
    public Result list(){
        //用log
        log.info("查询所有部门信息");
        List<Dept> deptList = deptService.findAll();
        return Result.success(deptList);
    }

    //根据id删除部门
    @DeleteMapping("/depts")
    public Result delete(Integer id){
        //log
        log.info("删除部门：{}",id);
        deptService.deleteById(id);
        return Result.success();
    }

    //添加部门
    @PostMapping("/depts")
     public Result add(@RequestBody Dept dept){
        //log
        log.info("添加部门：{}",dept);
        deptService.add(dept);
        return Result.success();
     }

     //根据ID查询部门
    @GetMapping("/depts/{id}")
    public Result getInfo(@PathVariable Integer id){
        //log
        log.info("查询部门ID：{}",id);
        Dept dept = deptService.getInfo(id);
        return Result.success(dept);
    }

    @PutMapping("/depts")
    public Result update(@RequestBody Dept dept){
        //log
        log.info("修改部门：{}",dept);
        deptService.update(dept);
        return Result.success();
    }
}
