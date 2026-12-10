package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.LevelPickupMapper;
import com.laserver.api.pojo.LevelPickup;
import com.laserver.api.service.LevelPickupService;
import org.springframework.stereotype.Service;

@Service
public class LevelPickupServiceImpl extends ServiceImpl<LevelPickupMapper, LevelPickup>
        implements LevelPickupService {
}
