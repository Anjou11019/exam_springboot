package com.example.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.example.entity.Account;
import com.example.service.AdminService;
import com.example.service.UserService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Date;

@Component
public class TokenUtils {
    @Resource
    AdminService adminService;
    @Resource
    UserService userService;

    static AdminService staticAdminService;
    static UserService staticUserService;

    //springboot启动时初始化静态变量
    @PostConstruct
    public void init(){
        staticAdminService = adminService;
        staticUserService = userService;
    }

    /*
    * 生成Token
    * */
    public static String createToken(String data,String sign){
        return JWT.create().withAudience(data)//设置接收者,将userId-Role存入Token中
                .withExpiresAt(DateUtil.offsetDay(new Date(), 1))//一天后过期
                .sign(Algorithm.HMAC256(sign));//使用HMAC256加密
    }

    /*
    * 获取当前登录的用户信息
    * */
    public static Account getCurrentUser(){
        Account account = null;
        //从请求头或参数中获取token
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String token = request.getHeader("token");
        if(StrUtil.isBlank(token)){
            token = request.getParameter("token");
        }
        //拿到token载荷数据 user_id 和 role
        String audience = JWT.decode(token).getAudience().get(0);
        String[] split = audience.split("-");
        String userId = split[0];
        String role = split[1];
        //判断用户是否有权限访问该资源
        if("ADMIN".equals(role)){
            return staticAdminService.selectById(userId);
        }else if("USER".equals(role)){
            return staticUserService.selectById(userId);
        }
        return null;
    }
}
