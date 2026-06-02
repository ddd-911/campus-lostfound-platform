package com.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lostfound.entity.Admin;
import com.lostfound.mapper.AdminMapper;
import com.lostfound.service.AdminService;
import com.lostfound.util.Result;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements AdminService {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public Result login(String adminName, String password) {
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Admin::getAdminName, adminName);
        Admin admin = this.getOne(wrapper);
        if (admin == null) {
            return Result.unauthorized("账号或密码错误");
        }
        if (!encoder.matches(password, admin.getPassword())) {
            return Result.unauthorized("账号或密码错误");
        }
        admin.setPassword(null);
        return Result.success("登录成功", admin);
    }
}
