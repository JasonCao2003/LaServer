package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.QuestStatMapper;
import com.laserver.api.pojo.QuestStat;
import com.laserver.api.service.QuestStatService;
import org.springframework.stereotype.Service;

@Service
public class QuestStatServiceImpl extends ServiceImpl<QuestStatMapper, QuestStat>
        implements QuestStatService {
}
