package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.SeasonUnlockMapper;
import com.laserver.api.pojo.SeasonUnlock;
import com.laserver.api.service.SeasonUnlockService;
import org.springframework.stereotype.Service;

@Service
public class SeasonUnlockServiceImpl extends ServiceImpl<SeasonUnlockMapper, SeasonUnlock>
        implements SeasonUnlockService {
}
