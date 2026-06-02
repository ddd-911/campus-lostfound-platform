package com.lostfound.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lostfound.entity.Admin;
import com.lostfound.util.Result;

public interface AdminService extends IService<Admin> {
    Result login(String adminName, String password);
}
