package com.lostfound.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lostfound.entity.ClaimRecord;
import com.lostfound.mapper.ClaimRecordMapper;
import com.lostfound.service.ClaimRecordService;
import org.springframework.stereotype.Service;

@Service
public class ClaimRecordServiceImpl extends ServiceImpl<ClaimRecordMapper, ClaimRecord> implements ClaimRecordService {
}
