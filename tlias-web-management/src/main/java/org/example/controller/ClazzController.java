package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.pojo.Clazz;
import org.example.pojo.ClazzQueryParam;
import org.example.pojo.PageResult;
import org.example.pojo.Result;
import org.example.service.ClazzService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/clazzs")
public class ClazzController {

    //自动注入clazzService对象
    @Autowired
    private ClazzService clazzService;
    //查询班级基本信息
    @GetMapping
    public Result clazzList(ClazzQueryParam clazzQueryParam){
        log.info("查询班级基本信息");
        //调用clazzService查询班级基本信息，用PageResult封装
        PageResult<Clazz> pageResult = clazzService.page(clazzQueryParam);
        return Result.success(pageResult);
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id){
        log.info("删除班级信息，参数：{}", id);
        clazzService.delete(id);
        return Result.success();
    }

    @PostMapping
    public Result add(@RequestBody Clazz clazz){
        log.info("添加班级信息，参数：{}", clazz);
        clazzService.add(clazz);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id){
        log.info("根据ID查询班级信息，参数：{}", id);
        Clazz clazz = clazzService.getById(id);
        return Result.success(clazz);
    }

    @GetMapping("/list")
    public Result listAll(){
        log.info("查询全部班级信息");
        List<Clazz> clazzList = clazzService.findAll();
        return Result.success(clazzList);
    }

    @PutMapping
    public Result update(@RequestBody Clazz clazz){
        log.info("修改班级信息，参数：{}", clazz);
        clazzService.update(clazz);
        return Result.success();
    }
}
