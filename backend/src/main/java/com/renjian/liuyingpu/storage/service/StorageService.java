package com.renjian.liuyingpu.storage.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.renjian.liuyingpu.common.BizException;
import com.renjian.liuyingpu.common.CurrentUserContext;
import com.renjian.liuyingpu.common.ErrorCode;
import com.renjian.liuyingpu.config.AppProperties;
import com.renjian.liuyingpu.storage.dto.StorageDtos;
import com.renjian.liuyingpu.storage.entity.OssFile;
import com.renjian.liuyingpu.storage.mapper.OssFileMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class StorageService {
    private static final List<String> IMAGE_TYPES = List.of("image/jpeg", "image/png");
    private static final List<String> VIDEO_TYPES = List.of("video/mp4", "video/quicktime");
    private static final long MB = 1024L * 1024L;
    private static final long DEFAULT_VIDEO_LIMIT_MB = 500L;
    private static final long MULTIPART_OVERHEAD_ALLOWANCE_BYTES = 128L * 1024L;

    private final OssFileMapper ossFileMapper;
    private final AppProperties appProperties;
    private final OssPostPolicySigner ossPostPolicySigner;

    public StorageService(OssFileMapper ossFileMapper,
                          AppProperties appProperties,
                          OssPostPolicySigner ossPostPolicySigner) {
        this.ossFileMapper = ossFileMapper;
        this.appProperties = appProperties;
        this.ossPostPolicySigner = ossPostPolicySigner;
    }

    @Transactional
    public StorageDtos.PrepareUploadResponse prepare(StorageDtos.PrepareUploadRequest request) {
        String bizType = normalizeBizType(request.bizType());
        validate(request, bizType);

        LocalDateTime now = LocalDateTime.now();
        String bucket = bucketFor(bizType);
        String objectKey = objectKey(bizType, request.fileName());
        String endpoint = empty(appProperties.oss().endpoint());
        boolean stsConfigured = !empty(appProperties.oss().stsRoleArn()).isBlank();
        boolean ossConfigured = !endpoint.isBlank();
        LocalDateTime expiresAt = now.plusMinutes(uploadExpireMinutes());
        String uploadUrl = ossConfigured ? uploadUrl(bucket, endpoint) : "https://oss-dev.local/" + bucket;
        String publicUrl = ossConfigured ? publicUrl(bucket, endpoint, objectKey) : uploadUrl + "/" + objectKey;
        Map<String, String> headers = ossConfigured && !stsConfigured ? Map.of() : Map.of("Content-Type", request.contentType());
        Map<String, String> formData = ossConfigured && !stsConfigured
                ? signedFormData(objectKey, request.contentType(), maxAllowedBytes(bizType), expiresAt)
                : Map.of();
        String uploadMode = ossConfigured ? (stsConfigured ? "OSS_STS_REQUIRED" : "OSS_POST_POLICY") : "LOCAL_MOCK";

        OssFile file = new OssFile();
        file.setOwnerUserId(CurrentUserContext.get().userId());
        file.setBizType(bizType);
        file.setBizId(request.bizId());
        file.setBucketName(bucket);
        file.setObjectKey(objectKey);
        file.setPublicUrl(publicUrl);
        file.setContentType(request.contentType());
        file.setFileExt(ext(request.fileName()));
        file.setFileSize(request.fileSize());
        file.setWidth(request.width());
        file.setHeight(request.height());
        file.setDurationSeconds(request.durationSeconds());
        file.setChecksum(request.checksum());
        file.setStatus("UPLOAD_PENDING");
        file.setScanStatus("PENDING");
        file.setExtensionJson("{\"uploadMode\":\"" + uploadMode + "\"}");
        file.setCreatedAt(now);
        file.setUpdatedAt(now);
        ossFileMapper.insert(file);

        return new StorageDtos.PrepareUploadResponse(
                file.getId(),
                bucket,
                objectKey,
                publicUrl,
                uploadMode,
                uploadUrl,
                headers,
                formData,
                expiresAt,
                Map.of(
                        "maxImageSizeMb", appProperties.feature().communityImageLimitMb(),
                        "maxVideoSizeMb", DEFAULT_VIDEO_LIMIT_MB,
                        "maxVideoDurationSeconds", appProperties.feature().communityVideoDurationSeconds(),
                        "allowedImageTypes", IMAGE_TYPES,
                        "allowedVideoTypes", VIDEO_TYPES,
                        "stsRoleArn", empty(appProperties.oss().stsRoleArn()),
                        "stsRegionId", empty(appProperties.oss().stsRegionId())
                )
        );
    }

    @Transactional
    public OssFile complete(Long fileId, StorageDtos.CompleteUploadRequest request) {
        OssFile file = detail(fileId);
        file.setStatus(request.status());
        if (request.publicUrl() != null && !request.publicUrl().isBlank()) {
            file.setPublicUrl(request.publicUrl());
        }
        if (request.checksum() != null && !request.checksum().isBlank()) {
            file.setChecksum(request.checksum());
        }
        file.setUpdatedAt(LocalDateTime.now());
        ossFileMapper.updateById(file);
        return file;
    }

    public Page<OssFile> adminList(String bizType, String status, int page, int size) {
        var query = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OssFile>()
                .isNull(OssFile::getDeletedAt)
                .orderByDesc(OssFile::getCreatedAt);
        if (bizType != null && !bizType.isBlank()) {
            query.eq(OssFile::getBizType, normalizeBizType(bizType));
        }
        if (status != null && !status.isBlank()) {
            query.eq(OssFile::getStatus, status);
        }
        return ossFileMapper.selectPage(Page.of(page, size), query);
    }

    private OssFile detail(Long fileId) {
        OssFile file = ossFileMapper.selectById(fileId);
        if (file == null || file.getDeletedAt() != null) {
            throw new BizException(ErrorCode.SYS_NOT_FOUND, Map.of("fileId", fileId));
        }
        return file;
    }

    private void validate(StorageDtos.PrepareUploadRequest request, String bizType) {
        String contentType = request.contentType().toLowerCase(Locale.ROOT);
        if (bizType.contains("IMAGE") || bizType.contains("AVATAR") || bizType.contains("LOGO") || bizType.contains("COVER")) {
            if (!IMAGE_TYPES.contains(contentType)) {
                throw new BizException(ErrorCode.FILE_UNSUPPORTED, Map.of("contentType", request.contentType()));
            }
            long maxBytes = appProperties.feature().communityImageLimitMb() * MB;
            if (request.fileSize() > maxBytes) {
                throw new BizException(ErrorCode.FILE_TOO_LARGE, Map.of("maxBytes", maxBytes, "fileSize", request.fileSize()));
            }
            return;
        }
        if (bizType.contains("VIDEO")) {
            if (!VIDEO_TYPES.contains(contentType)) {
                throw new BizException(ErrorCode.FILE_UNSUPPORTED, Map.of("contentType", request.contentType()));
            }
            long maxBytes = DEFAULT_VIDEO_LIMIT_MB * MB;
            if (request.fileSize() > maxBytes) {
                throw new BizException(ErrorCode.FILE_TOO_LARGE, Map.of("maxBytes", maxBytes, "fileSize", request.fileSize()));
            }
            if (request.durationSeconds() != null && request.durationSeconds() > appProperties.feature().communityVideoDurationSeconds()) {
                throw new BizException(ErrorCode.COMMUNITY_VIDEO_TOO_LONG, Map.of("maxSeconds", appProperties.feature().communityVideoDurationSeconds()));
            }
            return;
        }
        throw new BizException(ErrorCode.FILE_UPLOAD_BIZ_UNSUPPORTED, Map.of("bizType", request.bizType()));
    }

    private String bucketFor(String bizType) {
        if (bizType.startsWith("COMMUNITY")) {
            return appProperties.oss().bucketCommunityMedia();
        }
        if (bizType.contains("PRIVATE")) {
            return appProperties.oss().bucketPrivateAssets();
        }
        return appProperties.oss().bucketPublicAssets();
    }

    private String objectKey(String bizType, String fileName) {
        LocalDate today = LocalDate.now();
        String safeName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");
        return "%s/%04d/%02d/%02d/%s-%s".formatted(
                bizType.toLowerCase(Locale.ROOT).replace('_', '-'),
                today.getYear(),
                today.getMonthValue(),
                today.getDayOfMonth(),
                UUID.randomUUID(),
                safeName
        );
    }

    private String normalizeBizType(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private String ext(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot >= 0 ? fileName.substring(dot + 1).toLowerCase(Locale.ROOT) : "";
    }

    private Map<String, String> signedFormData(String objectKey, String contentType, long maxBytes, LocalDateTime expiresAt) {
        String accessKeyId = empty(appProperties.oss().accessKeyId());
        String accessKeySecret = empty(appProperties.oss().accessKeySecret());
        if (accessKeyId.isBlank() || accessKeySecret.isBlank()) {
            throw new BizException(ErrorCode.FILE_OSS_CREDENTIAL_INVALID, Map.of("missing", "ALIYUN_OSS_ACCESS_KEY_ID/SECRET"));
        }
        return ossPostPolicySigner.sign(
                accessKeyId,
                accessKeySecret,
                objectKey,
                contentType,
                maxBytes + MULTIPART_OVERHEAD_ALLOWANCE_BYTES,
                expiresAt.atZone(ZoneId.systemDefault()).toInstant()
        );
    }

    private long maxAllowedBytes(String bizType) {
        if (bizType.contains("VIDEO")) {
            return DEFAULT_VIDEO_LIMIT_MB * MB;
        }
        return appProperties.feature().communityImageLimitMb() * MB;
    }

    private int uploadExpireMinutes() {
        return appProperties.oss().uploadExpireMinutes() > 0 ? appProperties.oss().uploadExpireMinutes() : 15;
    }

    private String uploadUrl(String bucket, String endpoint) {
        String normalizedEndpoint = endpointWithProtocol(endpoint);
        return normalizedEndpoint.replaceFirst("https?://", "https://" + bucket + ".").replaceAll("/$", "");
    }

    private String publicUrl(String bucket, String endpoint, String objectKey) {
        String publicBaseUrl = empty(appProperties.oss().publicBaseUrl());
        String baseUrl = publicBaseUrl.isBlank() ? uploadUrl(bucket, endpoint) : publicBaseUrl.replaceAll("/$", "");
        return baseUrl + "/" + objectKey;
    }

    private String endpointWithProtocol(String endpoint) {
        String trimmed = endpoint.trim().replaceAll("/$", "");
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed;
        }
        return "https://" + trimmed;
    }

    private String empty(String value) {
        return value == null ? "" : value;
    }
}
