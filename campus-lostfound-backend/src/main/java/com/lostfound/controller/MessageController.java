package com.lostfound.controller;

import com.lostfound.entity.Message;
import com.lostfound.entity.StudentUser;
import com.lostfound.mapper.StudentUserMapper;
import com.lostfound.service.MessageService;
import com.lostfound.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/message")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @Autowired
    private StudentUserMapper studentUserMapper;

    @GetMapping("/list")
    public Result list(@RequestParam Integer publishType, @RequestParam Long publishId) {
        List<Message> list = messageService.getMessagesWithUser(publishType, publishId);
        return Result.success(list);
    }

    @PostMapping("/add")
    public Result add(@RequestBody Message message) {
        messageService.save(message);
        // 填充用户名
        StudentUser user = studentUserMapper.selectById(message.getFromUserId());
        if (user != null) {
            message.setFromUserName(user.getRealName());
        }
        return Result.success("留言成功", message);
    }
}
