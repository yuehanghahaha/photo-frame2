package com.renjian.liuyingpu.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Security security, Oss oss, Feature feature) {
    public record Security(boolean devBypassEnabled, int smsCodeTtlSeconds, int accessTokenTtlMinutes,
                           int refreshTokenTtlDays, String tokenSecret) {
    }

    public record Oss(String endpoint,
                      String publicBaseUrl,
                      String accessKeyId,
                      String accessKeySecret,
                      String stsRoleArn,
                      String stsRegionId,
                      int uploadExpireMinutes,
                      String bucketPublicAssets,
                      String bucketCommunityMedia,
                      String bucketPrivateAssets) {
    }

    public record Feature(int batchLimit, int communityImageLimitMb, int communityImageCountLimit,
                          int communityVideoDurationSeconds, int defaultJpegQuality) {
    }
}
