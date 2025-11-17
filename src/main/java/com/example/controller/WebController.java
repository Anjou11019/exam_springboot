package com.example.controller;

import com.example.common.Result;
import com.example.entity.Account;
import com.example.entity.Admin;
import com.example.entity.User;
import com.example.exception.CustomerException;
import com.example.service.AdminService;
import com.example.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WebController {
    @Resource
    AdminService adminService;

    @Resource
    UserService userService;//注入AdminService的实例

    //表示这是一个get请求的接口
    @GetMapping("/hello")//接口的路径.全局唯一
    public Result hello(){
        return Result.success("Hello World");
    }

    //admin接口，调用AdminService的admin方法
    @GetMapping("/admin")
    public Result admin(String name){
        String admin = adminService.admin(name);
        return Result.success(admin);
    }

    @PostMapping("/login")
    public Result login(@RequestBody Account account){
        Account dbAccount = null;
        if("ADMIN".equals(account.getRole())){//如果是管理员
            dbAccount = adminService.login(account);   //调用AdminService的login方法
        }else if("USER".equals(account.getRole())){//如果是普通用户
            dbAccount = userService.login(account);   //调用UserService的login方法
        }else{
            throw new CustomerException("角色不存在");
        }
        return Result.success(dbAccount);
    }

    @PostMapping("/register")
    public Result login(@RequestBody User user){
        userService.register(user);   //调用AdminService的login方法
        return Result.success();
    }

}
