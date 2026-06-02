package com.lostfound.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lostfound.entity.StudentUser;
import com.lostfound.util.Result;

public interface StudentUserService extends IService<StudentUser> {
    Result login(String username, String password);
    Result register(StudentUser user);
}
