package com.renjian.liuyingpu.storage.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.renjian.liuyingpu.common.BizException;
import com.renjian.liuyingpu.common.ErrorCode;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class OssPostPolicySigner {
    private final ObjectMapper objectMapper;

    public OssPostPolicySigner(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Map<String, String> sign(String accessKeyId,
                                    String accessKeySecret,
                                    String objectKey,
                                    String contentType,
                                    long maxBytes,
                                    Instant expiresAt) {
        String policy = policy(objectKey, contentType, maxBytes, expiresAt);
        String signature = hmacSha1(accessKeySecret, policy);
        Map<String, String> formData = new LinkedHashMap<>();
        formData.put("key", objectKey);
        formData.put("OSSAccessKeyId", accessKeyId);
        formData.put("policy", policy);
        formData.put("Signature", signature);
        formData.put("success_action_status", "200");
        formData.put("Content-Type", contentType);
        return formData;
    }

    private String policy(String objectKey, String contentType, long maxBytes, Instant expiresAt) {
        Map<String, Object> policy = Map.of(
                "expiration", expiresAt.toString(),
                "conditions", List.of(
                        List.of("eq", "$key", objectKey),
                        List.of("eq", "$Content-Type", contentType),
                        List.of("content-length-range", 1, maxBytes),
                        List.of("eq", "$success_action_status", "200")
                )
        );
        try {
            String json = objectMapper.writeValueAsString(policy);
            return Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
        } catch (JsonProcessingException exception) {
            throw new BizException(ErrorCode.FILE_OSS_CREDENTIAL_INVALID, Map.of("stage", "policy-json"));
        }
    }

    private String hmacSha1(String accessKeySecret, String policy) {
        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(accessKeySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA1"));
            return Base64.getEncoder().encodeToString(mac.doFinal(policy.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new BizException(ErrorCode.FILE_OSS_CREDENTIAL_INVALID, Map.of("stage", "policy-sign"));
        }
    }
}
