package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.UserWingBuffMapper;
import com.laserver.api.pojo.UserWingBuff;
import com.laserver.api.service.UserWingBuffService;
import org.springframework.stereotype.Service;

@Service
public class UserWingBuffServiceImpl extends ServiceImpl<UserWingBuffMapper, UserWingBuff>
        implements UserWingBuffService {
}
