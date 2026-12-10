package com.laserver.api.service.impl;

import com.laserver.api.mapper.BoatFollowMapper;
import com.laserver.api.pojo.BoatFollow;
import com.laserver.api.service.BoatFollowService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BoatFollowServiceImpl implements BoatFollowService {

    private final BoatFollowMapper boatFollowMapper;

    @Override
    public BoatFollow getByKey(String userId, String creator) {
        return boatFollowMapper.selectByKey(userId, creator);
    }

    @Override
    public boolean save(BoatFollow row) {
        return boatFollowMapper.insert(row) > 0;
    }

    @Override
    public boolean updateByKey(BoatFollow row) {
        return boatFollowMapper.updateByKey(row) > 0;
    }

    @Override
    public boolean removeByKey(String userId, String creator) {
        return boatFollowMapper.deleteByKey(userId, creator) > 0;
    }
}
