package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.UserSurveyMapper;
import com.laserver.api.pojo.UserSurvey;
import com.laserver.api.service.UserSurveyService;
import org.springframework.stereotype.Service;

@Service
public class UserSurveyServiceImpl extends ServiceImpl<UserSurveyMapper, UserSurvey>
        implements UserSurveyService {
}
