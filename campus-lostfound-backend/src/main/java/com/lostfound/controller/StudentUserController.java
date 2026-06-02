package com.lostfound.controller;

import com.lostfound.entity.StudentUser;
import com.lostfound.service.StudentUserService;
import com.lostfound.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class StudentUserController {

    @Autowired
    private StudentUserService studentUserService;

    @PostMapping("/login")
    public Result login(@RequestBody StudentUser user) {
        return studentUserService.login(user.getUsername(), user.getPassword());
    }

    @PostMapping("/register")
    public Result register(@RequestBody StudentUser user) {
        return studentUserService.register(user);
    }

    @GetMapping("/info/{id}")
    public Result getInfo(@PathVariable Long id) {
        StudentUser user = studentUserService.getById(id);
        if (user != null) user.setPassword(null);
        return Result.success(user);
    }

    @PutMapping("/update")
    public Result updateInfo(@RequestBody StudentUser user) {
        studentUserService.updateById(user);
        return Result.success("修改成功");
    }

    @GetMapping("/list")
    public Result list() {
        java.util.List<StudentUser> list = studentUserService.list();
        list.forEach(u -> u.setPassword(null));
        return Result.success(list);
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        studentUserService.removeById(id);
        return Result.success("删除成功");
    }
}
