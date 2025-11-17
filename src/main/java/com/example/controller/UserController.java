package com.example.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.example.common.Result;
import com.example.entity.User;
import com.example.service.UserService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/user")

public class UserController {

    @Resource
    UserService userService;

    @PostMapping("/add")
    public Result add(@RequestBody User user){//@RequestBody接受JSON数据
        userService.add(user);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody User user){//@RequestBody接受JSON数据
        userService.update(user);
        return Result.success();
    }
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id){//@PathVariable接受前端的路径参数
        userService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<User> list){//@RequestBody接受JSON数据
        userService.deleteBatch(list);
        return Result.success();
    }

    @GetMapping("/selectAll") //完整的前缀为http:/9999/user/selectAll
    public Result selectAll(User user){
        List<User> userList = userService.selectAll(user);
        return Result.success(userList);
    }

    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             User user){//提供最少两个参数：当前页码和每页显示的个数
        //分页对象：total总个数，list返回的数据数组，pageNum当前页码，pageSize每页显示的个数 使用PageHelper插件
        PageInfo<User> pageInfo = userService.selectPage(pageNum, pageSize,user);
        return Result.success(pageInfo);//返回的是分页对象
    }

    /*
     * 导出数据接口,通过流的方式导出数据
     * ids参数可以指定要导出的id列表，为空时导出所有数据 ids:1,2,3
     * */
    @GetMapping("/export")
    public void exportData(User user, HttpServletResponse response) throws Exception {
        String ids = user.getIds();
        if (StrUtil.isNotBlank(ids)) {
            String[] idsArr = ids.split(",");
            user.setIdsArr(idsArr);
        }
        //拿到所有的数据
        List<User> list = userService.selectAll(user);
        //构建writer对象
        ExcelWriter writer = ExcelUtil.getWriter(true);
        //设置中文表头
        writer.addHeaderAlias("username","账号");
        writer.addHeaderAlias("name","名称");
        writer.addHeaderAlias("phone","电话");
        writer.addHeaderAlias("email","邮箱");
        //默认会将所有数据导出，添加该字段可以之导出设置的
        writer.setOnlyAlias(true);
        //写出数据到writer对象
        writer.write(list);
        //设置输出名称及输出流头信息
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
        String fileName = URLEncoder.encode("管理员数据", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName + ".xlsx");
        //写出到输出流，并关闭writer对象
        ServletOutputStream os =response.getOutputStream();
        writer.flush(os);
        writer.close();
        os.close();
    }

    /*
     * 批量导入接口实现
     * */
    @PostMapping("/import")
    public Result importData(MultipartFile file) throws Exception{
        //获取输入流，构建Reader对象
        InputStream inputStream =file.getInputStream();
        ExcelReader reader =ExcelUtil.getReader(inputStream);
        //通过reader读取excel数据
        reader.addHeaderAlias("账号","username");
        reader.addHeaderAlias("名称","name");
        reader.addHeaderAlias("电话","phone");
        reader.addHeaderAlias("邮箱","email");
        List<User> list =reader.readAll(User.class);
        //批量导入数据到数据库
        for(User user:list){
            userService.add(user);
        }
        return Result.success();
    }
}

