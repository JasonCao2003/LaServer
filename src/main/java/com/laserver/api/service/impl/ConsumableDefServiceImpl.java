package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.ConsumableDefMapper;
import com.laserver.api.pojo.ConsumableDef;
import com.laserver.api.service.ConsumableDefService;
import org.springframework.stereotype.Service;

@Service
public class ConsumableDefServiceImpl extends ServiceImpl<ConsumableDefMapper, ConsumableDef>
        implements ConsumableDefService {
}
