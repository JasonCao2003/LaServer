package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.PlayerQuestMapper;
import com.laserver.api.pojo.PlayerQuest;
import com.laserver.api.service.PlayerQuestService;
import org.springframework.stereotype.Service;

@Service
public class PlayerQuestServiceImpl extends ServiceImpl<PlayerQuestMapper, PlayerQuest>
        implements PlayerQuestService {
}
