package com.renjian.liuyingpu.common;

public record CurrentUser(Long userId, Long adminId, boolean devBypass) {
    public static CurrentUser anonymous() {
        return new CurrentUser(null, null, false);
    }
}
