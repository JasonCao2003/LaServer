package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.UserTrustGroupMapper;
import com.laserver.api.pojo.UserTrustGroup;
import com.laserver.api.service.UserTrustGroupService;
import org.springframework.stereotype.Service;

@Service
public class UserTrustGroupServiceImpl extends ServiceImpl<UserTrustGroupMapper, UserTrustGroup>
        implements UserTrustGroupService {
}
