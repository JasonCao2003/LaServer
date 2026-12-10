package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.SurveyMapper;
import com.laserver.api.pojo.Survey;
import com.laserver.api.service.SurveyService;
import org.springframework.stereotype.Service;

@Service
public class SurveyServiceImpl extends ServiceImpl<SurveyMapper, Survey>
        implements SurveyService {
}
