package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.VersionMapper;
import com.laserver.api.pojo.Version;
import com.laserver.api.service.VersionService;
import org.springframework.stereotype.Service;

@Service
public class VersionServiceImpl extends ServiceImpl<VersionMapper, Version>
        implements VersionService {
}
