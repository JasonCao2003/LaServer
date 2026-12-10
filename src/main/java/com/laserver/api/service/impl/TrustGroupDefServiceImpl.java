package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.TrustGroupDefMapper;
import com.laserver.api.pojo.TrustGroupDef;
import com.laserver.api.service.TrustGroupDefService;
import org.springframework.stereotype.Service;

@Service
public class TrustGroupDefServiceImpl extends ServiceImpl<TrustGroupDefMapper, TrustGroupDef>
        implements TrustGroupDefService {
}
