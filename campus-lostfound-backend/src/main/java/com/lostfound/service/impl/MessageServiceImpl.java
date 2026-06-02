package com.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lostfound.entity.Message;
import com.lostfound.entity.StudentUser;
import com.lostfound.mapper.MessageMapper;
import com.lostfound.mapper.StudentUserMapper;
import com.lostfound.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    @Autowired
    private StudentUserMapper studentUserMapper;

    /**
     * 获取留言并填充用户名
     */
    public List<Message> getMessagesWithUser(Integer publishType, Long publishId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getPublishType, publishType)
               .eq(Message::getPublishId, publishId)
               .orderByDesc(Message::getCreateTime);
        List<Message> list = this.list(wrapper);
        for (Message msg : list) {
            StudentUser user = studentUserMapper.selectById(msg.getFromUserId());
            if (user != null) {
                msg.setFromUserName(user.getRealName());
            }
        }
        return list;
    }
}
