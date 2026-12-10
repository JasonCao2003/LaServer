package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.SeasonQuestMapper;
import com.laserver.api.pojo.SeasonQuest;
import com.laserver.api.service.SeasonQuestService;
import org.springframework.stereotype.Service;

@Service
public class SeasonQuestServiceImpl extends ServiceImpl<SeasonQuestMapper, SeasonQuest>
        implements SeasonQuestService {
}
