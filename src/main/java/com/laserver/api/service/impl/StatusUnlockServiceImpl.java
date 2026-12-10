package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.StatusUnlockMapper;
import com.laserver.api.pojo.StatusUnlock;
import com.laserver.api.service.StatusUnlockService;
import org.springframework.stereotype.Service;

@Service
public class StatusUnlockServiceImpl extends ServiceImpl<StatusUnlockMapper, StatusUnlock>
        implements StatusUnlockService {
}
