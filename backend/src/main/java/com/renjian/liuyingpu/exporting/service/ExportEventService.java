package com.renjian.liuyingpu.exporting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.renjian.liuyingpu.common.BizException;
import com.renjian.liuyingpu.common.CurrentUserContext;
import com.renjian.liuyingpu.common.ErrorCode;
import com.renjian.liuyingpu.config.AppProperties;
import com.renjian.liuyingpu.exporting.dto.ExportDtos;
import com.renjian.liuyingpu.exporting.entity.ExportEvent;
import com.renjian.liuyingpu.exporting.mapper.ExportEventMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ExportEventService {
    private static final List<String> SUPPORTED_FORMATS = List.of("JPEG", "PNG");

    private final ExportEventMapper exportEventMapper;
    private final AppProperties appProperties;

    public ExportEventService(ExportEventMapper exportEventMapper, AppProperties appProperties) {
        this.exportEventMapper = exportEventMapper;
        this.appProperties = appProperties;
    }

    @Transactional
    public ExportEvent record(ExportDtos.ExportEventRequest request) {
        validate(request);
        ExportEvent event = toEntity(request);
        exportEventMapper.insert(event);
        return event;
    }

    @Transactional
    public List<ExportEvent> recordBatch(ExportDtos.BatchExportEventRequest request) {
        if (request.events().size() > appProperties.feature().batchLimit()) {
            throw new BizException(ErrorCode.EXPORT_BATCH_LIMIT, Map.of("max", appProperties.feature().batchLimit(), "actual", request.events().size()));
        }
        return request.events().stream().map(this::record).toList();
    }

    public Page<ExportEvent> adminList(Boolean success, String errorCode, int page, int size) {
        LambdaQueryWrapper<ExportEvent> query = new LambdaQueryWrapper<ExportEvent>()
                .orderByDesc(ExportEvent::getCreatedAt);
        if (success != null) {
            query.eq(ExportEvent::getSuccess, success);
        }
        if (errorCode != null && !errorCode.isBlank()) {
            query.eq(ExportEvent::getErrorCode, errorCode);
        }
        return exportEventMapper.selectPage(Page.of(page, size), query);
    }

    public Page<ExportEvent> myList(int page, int size) {
        Long userId = CurrentUserContext.get().userId() == null ? 1000001L : CurrentUserContext.get().userId();
        return exportEventMapper.selectPage(Page.of(page, size), new LambdaQueryWrapper<ExportEvent>()
                .eq(ExportEvent::getUserId, userId)
                .orderByDesc(ExportEvent::getCreatedAt));
    }

    public long countAll() {
        return exportEventMapper.selectCount(new LambdaQueryWrapper<>());
    }

    public long countSuccess() {
        return exportEventMapper.selectCount(new LambdaQueryWrapper<ExportEvent>().eq(ExportEvent::getSuccess, true));
    }

    public long countFailed() {
        return exportEventMapper.selectCount(new LambdaQueryWrapper<ExportEvent>().eq(ExportEvent::getSuccess, false));
    }

    public List<Map<String, Object>> errorRanking() {
        List<ExportEvent> failed = exportEventMapper.selectList(new LambdaQueryWrapper<ExportEvent>()
                .eq(ExportEvent::getSuccess, false)
                .isNotNull(ExportEvent::getErrorCode)
                .orderByDesc(ExportEvent::getCreatedAt)
                .last("LIMIT 200"));
        return failed.stream()
                .collect(java.util.stream.Collectors.groupingBy(ExportEvent::getErrorCode, java.util.stream.Collectors.counting()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(20)
                .map(entry -> Map.<String, Object>of("code", entry.getKey(), "count", entry.getValue()))
                .toList();
    }

    private ExportEvent toEntity(ExportDtos.ExportEventRequest request) {
        ExportEvent event = new ExportEvent();
        event.setUserId(CurrentUserContext.get().userId() == null ? 1000001L : CurrentUserContext.get().userId());
        event.setTemplateId(request.templateId());
        event.setTemplateVersionId(request.templateVersionId());
        event.setPotionId(request.potionId());
        event.setInputFormat(normalize(request.inputFormat()));
        event.setInputFileSize(request.inputFileSize());
        event.setInputWidth(request.inputWidth());
        event.setInputHeight(request.inputHeight());
        event.setOutputFormat(normalize(request.outputFormat()));
        event.setJpegQuality(request.jpegQuality());
        event.setOutputFileSize(request.outputFileSize());
        event.setOutputWidth(request.outputWidth());
        event.setOutputHeight(request.outputHeight());
        event.setBatchSize(request.batchSize());
        event.setBatchIndex(request.batchIndex());
        event.setSuccess(request.success());
        event.setErrorCode(request.errorCode());
        event.setDurationMs(request.durationMs());
        event.setSafeMode(Boolean.TRUE.equals(request.safeMode()));
        event.setAppVersion(request.appVersion());
        event.setDeviceModel(request.deviceModel());
        event.setExtensionJson(request.extensionJson() == null || request.extensionJson().isBlank() ? "{}" : request.extensionJson());
        event.setCreatedAt(LocalDateTime.now());
        return event;
    }

    private void validate(ExportDtos.ExportEventRequest request) {
        String inputFormat = normalize(request.inputFormat());
        String outputFormat = normalize(request.outputFormat());
        if (!SUPPORTED_FORMATS.contains(inputFormat)) {
            throw new BizException(ErrorCode.EXPORT_INPUT_FORMAT_UNSUPPORTED, Map.of("inputFormat", request.inputFormat()));
        }
        if (!SUPPORTED_FORMATS.contains(outputFormat)) {
            throw new BizException(ErrorCode.EXPORT_OUTPUT_FORMAT_UNSUPPORTED, Map.of("outputFormat", request.outputFormat()));
        }
        if ("JPEG".equals(outputFormat) && request.jpegQuality() != null && (request.jpegQuality() < 70 || request.jpegQuality() > 100)) {
            throw new BizException(ErrorCode.EXPORT_QUALITY_INVALID, Map.of("jpegQuality", request.jpegQuality()));
        }
        if (request.batchSize() > appProperties.feature().batchLimit() || request.batchIndex() > request.batchSize()) {
            throw new BizException(ErrorCode.EXPORT_BATCH_LIMIT, Map.of("batchSize", request.batchSize(), "batchIndex", request.batchIndex()));
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }
}
