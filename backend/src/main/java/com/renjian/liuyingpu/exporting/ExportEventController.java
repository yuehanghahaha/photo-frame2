package com.renjian.liuyingpu.exporting;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.renjian.liuyingpu.common.ApiResponse;
import com.renjian.liuyingpu.exporting.dto.ExportDtos;
import com.renjian.liuyingpu.exporting.entity.ExportEvent;
import com.renjian.liuyingpu.exporting.service.ExportEventService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping
public class ExportEventController {
    private final ExportEventService exportEventService;

    public ExportEventController(ExportEventService exportEventService) {
        this.exportEventService = exportEventService;
    }

    @PostMapping("/api/v1/export-events")
    public ApiResponse<ExportEvent> record(@Valid @RequestBody ExportDtos.ExportEventRequest request) {
        return ApiResponse.ok(exportEventService.record(request));
    }

    @PostMapping("/api/v1/export-events/batch")
    public ApiResponse<List<ExportEvent>> recordBatch(@Valid @RequestBody ExportDtos.BatchExportEventRequest request) {
        return ApiResponse.ok(exportEventService.recordBatch(request));
    }

    @GetMapping("/api/admin/v1/export-events")
    public ApiResponse<Page<ExportEvent>> adminList(@RequestParam(required = false) Boolean success,
                                                    @RequestParam(required = false) String errorCode,
                                                    @RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(exportEventService.adminList(success, errorCode, page, size));
    }
}
