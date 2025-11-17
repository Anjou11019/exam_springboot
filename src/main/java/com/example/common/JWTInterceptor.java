package com.example.common;


import cn.hutool.core.util.StrUtil;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.example.entity.Account;
import com.example.entity.Admin;
import com.example.exception.CustomerException;
import com.example.service.AdminService;
import com.example.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;


@Component
public class JWTInterceptor implements HandlerInterceptor {

    @Resource
    AdminService adminService;
    @Resource
    UserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //从请求头里拿到token
        String token = request.getHeader("token");
        //如果请求头里没有token，则从参数里拿一次
        if (StrUtil.isBlank(token)) {
            token = request.getParameter("token");
        }
        //认证token
        if(StrUtil.isBlank(token)){
            throw new CustomerException("401", "您没有权限访问该资源");
        }
        Account account = null;
        try{
            //拿到token载荷数据 user_id 和 role
            String audience = JWT.decode(token).getAudience().get(0);
            String[] split = audience.split("-");
            String userId = split[0];
            String role = split[1];
            //判断用户是否有权限访问该资源
            if("ADMIN".equals(role)){
                account = adminService.selectById(userId);
            }else if("USER".equals(role)){
                account = userService.selectById(userId);
            }
        }catch (Exception e){
            throw new CustomerException("401", "您没有权限访问该资源");
        }
        if(account == null){
            throw new CustomerException("401", "您没有权限访问该资源");
        }
        //验证签名
        try{
            JWTVerifier jwtVerifier = JWT.require(Algorithm.HMAC256(account.getPassword())).build();
            jwtVerifier.verify(token);
        }catch (Exception e){
            throw new CustomerException("401", "您没有权限访问该资源");
        }
        return true;
    }
}
