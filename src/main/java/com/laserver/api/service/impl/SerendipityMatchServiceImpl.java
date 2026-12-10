package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.SerendipityMatchMapper;
import com.laserver.api.pojo.SerendipityMatch;
import com.laserver.api.service.SerendipityMatchService;
import org.springframework.stereotype.Service;

@Service
public class SerendipityMatchServiceImpl extends ServiceImpl<SerendipityMatchMapper, SerendipityMatch>
        implements SerendipityMatchService {
}
