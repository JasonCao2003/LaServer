package com.laserver.api.service.impl;

import cn.hutool.core.util.StrUtil;
import com.laserver.api.dto.inventory.RemoveDyeRequest;
import com.laserver.api.exception.ApiException;
import com.laserver.api.pojo.ItemDye;
import com.laserver.api.pojo.User;
import com.laserver.api.service.InventoryService;
import com.laserver.api.service.ItemDyeService;
import com.laserver.api.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * 库存服务实现（迁移自 LaServer_PY service/inventory/*）。
 */
@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final UserService userService;
    private final ItemDyeService itemDyeService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> inventoryRemoveDye(RemoveDyeRequest req) {
        String userId = req != null ? req.resolveUserId() : null;
        String session = req != null ? req.getSession() : null;
        if (StrUtil.isBlank(userId) || StrUtil.isBlank(session)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, Map.of("status", "ERROR", "result", "error"));
        }
        User user = userService.findByIdAndSession(userId, session);
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, Map.of("status", "ERROR", "result", "error"));
        }
        if (StrUtil.isNotBlank(req.getUnlockName())) {
            itemDyeService.lambdaUpdate()
                    .eq(ItemDye::getUserId, user.getId())
                    .eq(ItemDye::getUnlockName, req.getUnlockName())
                    .remove();
        }
        return Map.of("status", "OK", "result", "ok");
    }
}
