package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.ForgeRateMapper;
import com.laserver.api.pojo.ForgeRate;
import com.laserver.api.service.ForgeRateService;
import org.springframework.stereotype.Service;

@Service
public class ForgeRateServiceImpl extends ServiceImpl<ForgeRateMapper, ForgeRate>
        implements ForgeRateService {
}
