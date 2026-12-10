package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.StatusUnlockDeletedMapper;
import com.laserver.api.pojo.StatusUnlockDeleted;
import com.laserver.api.service.StatusUnlockDeletedService;
import org.springframework.stereotype.Service;

@Service
public class StatusUnlockDeletedServiceImpl extends ServiceImpl<StatusUnlockDeletedMapper, StatusUnlockDeleted>
        implements StatusUnlockDeletedService {
}
