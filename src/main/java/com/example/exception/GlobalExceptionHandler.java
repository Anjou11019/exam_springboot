package com.example.exception;

import com.example.common.Result;
import com.example.controller.WebController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

/*
 *全局异常处理器
 */
@ControllerAdvice("com.example.controller")
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    @ExceptionHandler(Exception.class)
    @ResponseBody//将返回值直接转换为json数据
    public Result error(Exception e){
        log.error("系统异常",e);
        return Result.error("系统异常");//看控制台找到报错位置，修改错误信息
    }

    @ExceptionHandler(CustomerException.class)
    @ResponseBody//将返回值直接转换为json数据
    public Result customerError(CustomerException e){
        log.error("自定义错误",e);
        return Result.error(e.getCode(),e.getMsg());//看控制台找到报错位置，修改错误信息
    }

}
