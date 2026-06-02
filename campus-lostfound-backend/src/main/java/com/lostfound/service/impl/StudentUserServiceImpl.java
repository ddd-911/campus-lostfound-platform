package com.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lostfound.entity.StudentUser;
import com.lostfound.mapper.StudentUserMapper;
import com.lostfound.service.StudentUserService;
import com.lostfound.util.Result;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Service
public class StudentUserServiceImpl extends ServiceImpl<StudentUserMapper, StudentUser> implements StudentUserService {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public Result login(String username, String password) {
        LambdaQueryWrapper<StudentUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudentUser::getUsername, username);
        StudentUser user = this.getOne(wrapper);
        if (user == null) {
            return Result.unauthorized("学号或密码错误");
        }
        if (!encoder.matches(password, user.getPassword())) {
            return Result.unauthorized("学号或密码错误");
        }
        user.setPassword(null);
        return Result.success("登录成功", user);
    }

    @Override
    public Result register(StudentUser user) {
        // 检查学号是否已存在
        LambdaQueryWrapper<StudentUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudentUser::getUsername, user.getUsername());
        if (this.count(wrapper) > 0) {
            return Result.error("该学号已注册");
        }
        // 加密密码
        user.setPassword(encoder.encode(user.getPassword()));
        this.save(user);
        user.setPassword(null);
        return Result.success("注册成功", user);
    }
}
