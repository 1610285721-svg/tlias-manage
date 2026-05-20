package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.pojo.Emp;
import org.example.pojo.LoginInfo;
import org.example.pojo.Result;
import org.example.service.EmpService;
import org.example.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
public class LoginController {

    //注入empService
    @Autowired
    private EmpService empService;
    @PostMapping("/login")
    public Result login(@RequestBody Emp emp){

        LoginInfo info = empService.login(emp);
        if(info == null){
            log.info("登录失败，用户名或密码错误");
            return Result.error("用户名或密码错误");
        }
        log.info("登录，参数：{}", emp);
        Map<String, Object> claims = new HashMap<>();

        claims.put("id",emp.getId());
        claims.put("username",emp.getUsername());
        String jwt = JwtUtils.generatToken(claims);
        info.setToken(jwt);
        return Result.success(info);
    }
}
