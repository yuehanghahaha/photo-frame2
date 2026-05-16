package com.renjian.liuyingpu.config.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.renjian.liuyingpu.common.BizException;
import com.renjian.liuyingpu.common.CurrentUserContext;
import com.renjian.liuyingpu.common.ErrorCode;
import com.renjian.liuyingpu.config.entity.AppConfig;
import com.renjian.liuyingpu.config.mapper.AppConfigMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class AppConfigService {
    private final AppConfigMapper appConfigMapper;

    public AppConfigService(AppConfigMapper appConfigMapper) {
        this.appConfigMapper = appConfigMapper;
    }

    public List<AppConfig> listAll() {
        return appConfigMapper.selectList(new LambdaQueryWrapper<AppConfig>().orderByAsc(AppConfig::getConfigKey));
    }

    public List<AppConfig> clientVisible() {
        return appConfigMapper.selectList(new LambdaQueryWrapper<AppConfig>()
                .eq(AppConfig::getVisibleToClient, true)
                .orderByAsc(AppConfig::getConfigKey));
    }

    public AppConfig update(String configKey, String configValue, String valueType, String description, Boolean visibleToClient) {
        AppConfig config = appConfigMapper.selectById(configKey);
        if (config == null) {
            throw new BizException(ErrorCode.SYS_NOT_FOUND, Map.of("configKey", configKey));
        }
        if (configValue != null) {
            config.setConfigValue(configValue);
        }
        if (valueType != null && !valueType.isBlank()) {
            config.setValueType(valueType);
        }
        if (description != null) {
            config.setDescription(description);
        }
        if (visibleToClient != null) {
            config.setVisibleToClient(visibleToClient);
        }
        config.setUpdatedBy(CurrentUserContext.get().adminId());
        config.setUpdatedAt(LocalDateTime.now());
        appConfigMapper.updateById(config);
        return config;
    }
}
