package com.laserver.api.service;

import com.laserver.api.pojo.ColorDyeCurrency;

public interface ColorDyeCurrencyService {

    ColorDyeCurrency getByKey(String userId, String colorName);

    boolean save(ColorDyeCurrency row);

    boolean updateByKey(ColorDyeCurrency row);

    boolean removeByKey(String userId, String colorName);
}
