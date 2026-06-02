package com.lostfound.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lostfound.entity.Message;

import java.util.List;

public interface MessageService extends IService<Message> {
    List<Message> getMessagesWithUser(Integer publishType, Long publishId);
}
