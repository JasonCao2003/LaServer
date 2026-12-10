package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.SeasonQuestRewardMapper;
import com.laserver.api.pojo.SeasonQuestReward;
import com.laserver.api.service.SeasonQuestRewardService;
import org.springframework.stereotype.Service;

@Service
public class SeasonQuestRewardServiceImpl extends ServiceImpl<SeasonQuestRewardMapper, SeasonQuestReward>
        implements SeasonQuestRewardService {
}
