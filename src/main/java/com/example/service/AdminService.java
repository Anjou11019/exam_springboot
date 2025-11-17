package com.example.service;

import cn.hutool.core.util.StrUtil;
import com.example.entity.Account;
import com.example.entity.Admin;
import com.example.exception.CustomerException;
import com.example.mapper.AdminMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    @Resource // 注入AdminMapper
    AdminMapper adminMapper;

    public void add(Admin admin) {//添加管理员
        //验证账号重复
        Admin dbadmin = adminMapper.selectByUsername(admin.getUsername());
        if (dbadmin != null) {
            throw new CustomerException("账号重复");
        }
        //设置默认密码
        if(StrUtil.isBlank(admin.getPassword())){
            admin.setPassword("123456");
        }
        admin.setRole("ADMIN");
        adminMapper.insert(admin);
    }

    public void update(Admin admin) {//更新管理员
        adminMapper.updateByid(admin);

    }

    public void deleteById(Integer id) {//删除管理员
        adminMapper.deleteById(id);
    }

    public void deleteBatch(List<Admin> list) {
        for (Admin admin : list) {
            this.deleteById(admin.getId());
        }
    }

    public String admin(String name){
        if("admin".equals(name)){
            return "admin";
        }else{
            throw new CustomerException("账号错误");
        }
    }

    public Admin selectById(String id) {
        return adminMapper.selectById(id);
    }

    public List<Admin> selectAll(Admin admin){
        return adminMapper.selectAll(admin);
    }

    public PageInfo<Admin> selectPage(Integer pageNum, Integer pageSize,Admin admin) {
        //开启分页
        PageHelper.startPage(pageNum,pageSize);
        List<Admin> list = adminMapper.selectAll(admin);
        return PageInfo.of(list);
    }

    public Admin login(Account account) {
        //验证账号是否存在
        Admin dbadmin = adminMapper.selectByUsername(account.getUsername());
        if (dbadmin == null) {
            throw new CustomerException("账号不存在");
        }
        //验证密码是否正确
        if (!dbadmin.getPassword().equals(account.getPassword())) {
            throw new CustomerException("账号或密码错误");
        }
        //生成token并返回给前端
        String token = TokenUtils.createToken(dbadmin.getId() + "-" + "ADMIN", dbadmin.getPassword());
        dbadmin.setToken(token);
        return dbadmin;
    }

}
