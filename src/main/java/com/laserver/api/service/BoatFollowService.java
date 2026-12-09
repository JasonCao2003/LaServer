package com.laserver.api.service;

import com.laserver.api.pojo.BoatFollow;

public interface BoatFollowService {

    BoatFollow getByKey(String userId, String creator);

    boolean save(BoatFollow row);

    boolean updateByKey(BoatFollow row);

    boolean removeByKey(String userId, String creator);
}
