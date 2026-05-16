package com.renjian.liuyingpu.common;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    OK("RJLP-0000", "OK", HttpStatus.OK),

    SYS_UNKNOWN("RJLP-SYS-1000", "未知系统错误", HttpStatus.INTERNAL_SERVER_ERROR),
    SYS_VALIDATION_FAILED("RJLP-SYS-1001", "参数校验失败", HttpStatus.BAD_REQUEST),
    SYS_BAD_REQUEST("RJLP-SYS-1002", "请求体格式错误", HttpStatus.BAD_REQUEST),
    SYS_UNAUTHENTICATED("RJLP-SYS-1003", "未登录", HttpStatus.UNAUTHORIZED),
    SYS_FORBIDDEN("RJLP-SYS-1004", "无权限", HttpStatus.FORBIDDEN),
    SYS_TOO_MANY_REQUESTS("RJLP-SYS-1005", "请求过于频繁", HttpStatus.TOO_MANY_REQUESTS),
    SYS_DUPLICATED("RJLP-SYS-1006", "数据重复", HttpStatus.CONFLICT),
    SYS_NOT_FOUND("RJLP-SYS-1007", "资源不存在", HttpStatus.NOT_FOUND),
    SYS_STATE_CONFLICT("RJLP-SYS-1008", "状态冲突", HttpStatus.CONFLICT),

    AUTH_INVALID_PHONE("RJLP-AUTH-1101", "手机号格式错误", HttpStatus.BAD_REQUEST),
    AUTH_SMS_TOO_FREQUENT("RJLP-AUTH-1102", "验证码发送过于频繁", HttpStatus.TOO_MANY_REQUESTS),
    AUTH_SMS_INVALID("RJLP-AUTH-1103", "验证码错误", HttpStatus.BAD_REQUEST),
    AUTH_SMS_EXPIRED("RJLP-AUTH-1104", "验证码已过期", HttpStatus.BAD_REQUEST),
    AUTH_TOKEN_INVALID("RJLP-AUTH-1105", "Token 无效", HttpStatus.UNAUTHORIZED),
    AUTH_TOKEN_EXPIRED("RJLP-AUTH-1106", "Token 已过期", HttpStatus.UNAUTHORIZED),
    AUTH_ROLE_FORBIDDEN("RJLP-AUTH-1107", "后台角色无权限", HttpStatus.FORBIDDEN),
    AUTH_DEV_BYPASS_DISABLED("RJLP-AUTH-1108", "开发绕过登录在当前环境不可用", HttpStatus.FORBIDDEN),

    TEMPLATE_NOT_FOUND("RJLP-TEMPLATE-3001", "模板不存在", HttpStatus.NOT_FOUND),
    TEMPLATE_DUPLICATED("RJLP-TEMPLATE-3002", "模板编码重复", HttpStatus.CONFLICT),
    TEMPLATE_JSON_INVALID("RJLP-TEMPLATE-3003", "模板 JSON 错误", HttpStatus.BAD_REQUEST),
    TEMPLATE_VERSION_UNAVAILABLE("RJLP-TEMPLATE-3004", "模板版本不存在或下架", HttpStatus.NOT_FOUND),

    COMMUNITY_POST_NOT_FOUND("RJLP-COMMUNITY-4001", "帖子不存在", HttpStatus.NOT_FOUND),
    COMMUNITY_COMMENT_NOT_FOUND("RJLP-COMMUNITY-4002", "评论不存在", HttpStatus.NOT_FOUND),
    COMMUNITY_IMAGE_LIMIT("RJLP-COMMUNITY-4003", "图片数量超限", HttpStatus.BAD_REQUEST),
    COMMUNITY_IMAGE_TOO_LARGE("RJLP-COMMUNITY-4004", "图片大小超限", HttpStatus.BAD_REQUEST),
    COMMUNITY_VIDEO_TOO_LONG("RJLP-COMMUNITY-4005", "视频时长超限", HttpStatus.BAD_REQUEST),
    COMMUNITY_REPORT_NOT_FOUND("RJLP-COMMUNITY-4006", "举报不存在", HttpStatus.NOT_FOUND),
    COMMUNITY_REPORT_TARGET_INVALID("RJLP-COMMUNITY-4007", "举报对象类型不支持", HttpStatus.BAD_REQUEST),

    FILE_EMPTY("RJLP-FILE-5001", "文件为空", HttpStatus.BAD_REQUEST),
    FILE_TOO_LARGE("RJLP-FILE-5002", "文件过大", HttpStatus.PAYLOAD_TOO_LARGE),
    FILE_UNSUPPORTED("RJLP-FILE-5003", "文件类型不支持", HttpStatus.BAD_REQUEST),
    FILE_OSS_UPLOAD_FAILED("RJLP-FILE-5004", "上传阿里云 OSS 失败", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_OSS_DELETE_FAILED("RJLP-FILE-5005", "删除 OSS 文件失败", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_UPLOAD_BIZ_UNSUPPORTED("RJLP-FILE-5006", "上传业务类型不支持", HttpStatus.BAD_REQUEST),
    FILE_OSS_CREDENTIAL_INVALID("RJLP-FILE-5007", "OSS 临时凭证无效", HttpStatus.FORBIDDEN),

    EXPORT_DECODE_FAILED("RJLP-EXPORT-6001", "图片解码失败", HttpStatus.BAD_REQUEST),
    EXPORT_INPUT_FORMAT_UNSUPPORTED("RJLP-EXPORT-6002", "输入图片格式不支持", HttpStatus.BAD_REQUEST),
    EXPORT_OUTPUT_FORMAT_UNSUPPORTED("RJLP-EXPORT-6003", "输出图片格式不支持", HttpStatus.BAD_REQUEST),
    EXPORT_QUALITY_INVALID("RJLP-EXPORT-6004", "输出质量参数非法", HttpStatus.BAD_REQUEST),
    EXPORT_ENCODE_FAILED("RJLP-EXPORT-6005", "输出编码失败", HttpStatus.INTERNAL_SERVER_ERROR),
    EXPORT_EVENT_INVALID("RJLP-EXPORT-6006", "导出事件参数非法", HttpStatus.BAD_REQUEST),
    EXPORT_EVENT_SAVE_FAILED("RJLP-EXPORT-6007", "导出事件保存失败", HttpStatus.INTERNAL_SERVER_ERROR),
    EXPORT_BATCH_LIMIT("RJLP-EXPORT-6008", "批量数量超过 10 张", HttpStatus.BAD_REQUEST),

    LEARNING_NOT_FOUND("RJLP-LEARNING-7001", "互学内容不存在", HttpStatus.NOT_FOUND),
    LEARNING_CATEGORY_NOT_FOUND("RJLP-LEARNING-7002", "互学分类不存在", HttpStatus.BAD_REQUEST),
    LEARNING_ELITE_REQUIRED("RJLP-LEARNING-7003", "非精英用户不能投稿", HttpStatus.FORBIDDEN),

    FORCE_SELF_NOT_ALLOWED("RJLP-FORCE-8001", "不能给自己原力升级", HttpStatus.BAD_REQUEST),
    FORCE_WEEKLY_DUPLICATED("RJLP-FORCE-8002", "本周已给该用户原力升级", HttpStatus.CONFLICT),
    USER_NOT_FOUND("RJLP-USER-8101", "用户不存在", HttpStatus.NOT_FOUND),

    MEMBER_REQUIRED("RJLP-MEMBER-8501", "需要会员", HttpStatus.FORBIDDEN);

    private final String code;
    private final String message;
    private final HttpStatus status;

    ErrorCode(String code, String message, HttpStatus status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }

    public String code() {
        return code;
    }

    public String message() {
        return message;
    }

    public HttpStatus status() {
        return status;
    }
}
