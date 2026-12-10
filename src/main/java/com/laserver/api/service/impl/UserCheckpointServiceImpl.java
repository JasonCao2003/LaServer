package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.UserCheckpointMapper;
import com.laserver.api.pojo.UserCheckpoint;
import com.laserver.api.service.UserCheckpointService;
import org.springframework.stereotype.Service;

@Service
public class UserCheckpointServiceImpl extends ServiceImpl<UserCheckpointMapper, UserCheckpoint>
        implements UserCheckpointService {
}
