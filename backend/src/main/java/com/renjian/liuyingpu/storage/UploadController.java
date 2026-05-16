package com.renjian.liuyingpu.storage;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.renjian.liuyingpu.common.ApiResponse;
import com.renjian.liuyingpu.storage.dto.StorageDtos;
import com.renjian.liuyingpu.storage.entity.OssFile;
import com.renjian.liuyingpu.storage.service.StorageService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class UploadController {
    private final StorageService storageService;

    public UploadController(StorageService storageService) {
        this.storageService = storageService;
    }

    @PostMapping("/api/v1/uploads/prepare")
    public ApiResponse<StorageDtos.PrepareUploadResponse> prepare(@Valid @RequestBody StorageDtos.PrepareUploadRequest request) {
        return ApiResponse.ok(storageService.prepare(request));
    }

    @PostMapping("/api/v1/uploads/{fileId}/complete")
    public ApiResponse<OssFile> complete(@PathVariable Long fileId,
                                         @Valid @RequestBody StorageDtos.CompleteUploadRequest request) {
        return ApiResponse.ok(storageService.complete(fileId, request));
    }

    @GetMapping("/api/admin/v1/files")
    public ApiResponse<Page<OssFile>> adminFiles(@RequestParam(required = false) String bizType,
                                                 @RequestParam(required = false) String status,
                                                 @RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(storageService.adminList(bizType, status, page, size));
    }
}
