package com.example.service;

import cn.hutool.core.util.StrUtil;
import com.example.entity.Account;
import com.example.entity.User;
import com.example.exception.CustomerException;
import com.example.mapper.UserMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Resource // 注入UserMapper
    UserMapper userMapper;

    public void add(User user) {//添加普通用户
        //验证账号重复
        User dbuser = userMapper.selectByUsername(user.getUsername());
        if (dbuser != null) {
            throw new CustomerException("账号重复");
        }
        //设置默认密码
        if(StrUtil.isBlank(user.getPassword())){
            user.setPassword("123456");
        }
        //设置默认名称
        if(StrUtil.isBlank(user.getName())){
            user.setName(user.getUsername());
        }
        //设置默认角色
        user.setRole("USER");
        userMapper.insert(user);
    }

    public void update(User user) {//更新普通用户
        userMapper.updateByid(user);

    }

    public void deleteById(Integer id) {//删除普通用户
        userMapper.deleteById(id);
    }

    public void deleteBatch(List<User> list) {
        for (User user : list) {
            this.deleteById(user.getId());
        }
    }

    public String user(String name){
        if("user".equals(name)){
            return "user";
        }else{
            throw new CustomerException("账号错误");
        }
    }

    public User selectById(String userId) {
        return userMapper.selectById(userId);
    }

    public List<User> selectAll(User user){
        return userMapper.selectAll(user);
    }

    public PageInfo<User> selectPage(Integer pageNum, Integer pageSize,User user) {
        //开启分页
        PageHelper.startPage(pageNum,pageSize);
        List<User> list = userMapper.selectAll(user);
        return PageInfo.of(list);
    }

    public User login(Account account) {
        //验证账号是否存在
        User dbuser = userMapper.selectByUsername(account.getUsername());
        if (dbuser == null) {
            throw new CustomerException("账号不存在");
        }
        //验证密码是否正确
        if (!dbuser.getPassword().equals(account.getPassword())) {
            throw new CustomerException("账号或密码错误");
        }
        //生成token并返回给前端
        String token = TokenUtils.createToken(dbuser.getId() + "-" + "USER", dbuser.getPassword());
        dbuser.setToken(token);
        return dbuser;
    }

    public void register(User user) {
        this.add(user);
    }

}
