package com.laserver.api.service;

import com.laserver.api.pojo.ItemDye;

import java.util.List;

public interface ItemDyeService {

    List<ItemDye> listByUserId(String userId);

    ItemDye getByKey(String userId, String unlockName);

    boolean save(ItemDye row);

    boolean updateByKey(ItemDye row);

    boolean removeByKey(String userId, String unlockName);
}
