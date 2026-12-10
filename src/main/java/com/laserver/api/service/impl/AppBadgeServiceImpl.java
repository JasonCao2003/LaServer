package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.AppBadgeMapper;
import com.laserver.api.pojo.AppBadge;
import com.laserver.api.service.AppBadgeService;
import org.springframework.stereotype.Service;

@Service
public class AppBadgeServiceImpl extends ServiceImpl<AppBadgeMapper, AppBadge>
        implements AppBadgeService {
}
