package com.renjian.liuyingpu.storage.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.renjian.liuyingpu.common.BizException;
import com.renjian.liuyingpu.common.CurrentUser;
import com.renjian.liuyingpu.common.CurrentUserContext;
import com.renjian.liuyingpu.config.AppProperties;
import com.renjian.liuyingpu.storage.dto.StorageDtos;
import com.renjian.liuyingpu.storage.entity.OssFile;
import com.renjian.liuyingpu.storage.mapper.OssFileMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doAnswer;

@ExtendWith(MockitoExtension.class)
class StorageServiceTest {
    @Mock
    private OssFileMapper ossFileMapper;

    @AfterEach
    void tearDown() {
        CurrentUserContext.clear();
    }

    @Test
    void prepareReturnsLimitedOssPostPolicy() {
        CurrentUserContext.set(new CurrentUser(1000001L, null, true));
        doAnswer(invocation -> {
            OssFile file = invocation.getArgument(0);
            file.setId(88L);
            return 1;
        }).when(ossFileMapper).insert(any(OssFile.class));
        StorageService service = service("oss-cn-hangzhou.aliyuncs.com", "ak-test", "sk-test");

        StorageDtos.PrepareUploadResponse response = service.prepare(new StorageDtos.PrepareUploadRequest(
                "COMMUNITY_IMAGE",
                7L,
                "daily.png",
                "image/png",
                1024L,
                1280,
                720,
                null,
                "checksum"
        ));

        assertEquals("OSS_POST_POLICY", response.uploadMode());
        assertEquals("https://rjlp-community-media.oss-cn-hangzhou.aliyuncs.com", response.uploadUrl());
        assertEquals("ak-test", response.formData().get("OSSAccessKeyId"));
        assertFalse(response.formData().containsValue("sk-test"));
        assertTrue(response.formData().get("key").startsWith("community-image/"));

        String policyJson = new String(Base64.getDecoder().decode(response.formData().get("policy")), StandardCharsets.UTF_8);
        assertTrue(policyJson.contains("\"$key\""));
        assertTrue(policyJson.contains(response.objectKey()));
        assertTrue(policyJson.contains("content-length-range"));
    }

    @Test
    void configuredEndpointRequiresCredentials() {
        StorageService service = service("oss-cn-hangzhou.aliyuncs.com", "", "");

        assertThrows(BizException.class, () -> service.prepare(new StorageDtos.PrepareUploadRequest(
                "COMMUNITY_IMAGE",
                null,
                "daily.jpg",
                "image/jpeg",
                1024L,
                null,
                null,
                null,
                null
        )));
    }

    private StorageService service(String endpoint, String accessKeyId, String accessKeySecret) {
        AppProperties properties = new AppProperties(
                new AppProperties.Security(true, 300, 120, 30, "12345678901234567890123456789012"),
                new AppProperties.Oss(
                        endpoint,
                        "",
                        accessKeyId,
                        accessKeySecret,
                        "",
                        "cn-hangzhou",
                        15,
                        "rjlp-public-assets",
                        "rjlp-community-media",
                        "rjlp-private-assets"
                ),
                new AppProperties.Feature(10, 50, 9, 120, 95)
        );
        ObjectMapper objectMapper = new ObjectMapper();
        return new StorageService(ossFileMapper, properties, new OssPostPolicySigner(objectMapper));
    }
}
