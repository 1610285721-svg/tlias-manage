package org.example.controller;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.example.mapper.EmpLogMapper;
import org.example.pojo.EmpLog;
import org.example.pojo.PageResult;
import org.example.pojo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
public class LogController {

    @Autowired
    private EmpLogMapper empLogMapper;

    @GetMapping("/log/page")
    public Result page(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("查询操作日志，page={}, pageSize={}", page, pageSize);
        PageHelper.startPage(page, pageSize);
        List<EmpLog> list = empLogMapper.findAll();
        Page<EmpLog> p = (Page<EmpLog>) list;
        return Result.success(new PageResult<>(p.getTotal(), p.getResult()));
    }
}
