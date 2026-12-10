package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.AchievementStatMapper;
import com.laserver.api.pojo.AchievementStat;
import com.laserver.api.service.AchievementStatService;
import org.springframework.stereotype.Service;

@Service
public class AchievementStatServiceImpl extends ServiceImpl<AchievementStatMapper, AchievementStat>
        implements AchievementStatService {
}
