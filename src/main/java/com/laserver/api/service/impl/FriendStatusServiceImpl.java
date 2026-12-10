package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.FriendStatusMapper;
import com.laserver.api.pojo.FriendStatus;
import com.laserver.api.service.FriendStatusService;
import org.springframework.stereotype.Service;

@Service
public class FriendStatusServiceImpl extends ServiceImpl<FriendStatusMapper, FriendStatus>
        implements FriendStatusService {
}
