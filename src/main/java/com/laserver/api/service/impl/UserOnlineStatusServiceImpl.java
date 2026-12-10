package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.UserOnlineStatusMapper;
import com.laserver.api.pojo.UserOnlineStatus;
import com.laserver.api.service.UserOnlineStatusService;
import org.springframework.stereotype.Service;

@Service
public class UserOnlineStatusServiceImpl extends ServiceImpl<UserOnlineStatusMapper, UserOnlineStatus>
        implements UserOnlineStatusService {
}
