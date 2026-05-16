package com.renjian.liuyingpu.common;

public final class CurrentUserContext {
    private static final ThreadLocal<CurrentUser> HOLDER = ThreadLocal.withInitial(CurrentUser::anonymous);

    private CurrentUserContext() {
    }

    public static void set(CurrentUser currentUser) {
        HOLDER.set(currentUser);
    }

    public static CurrentUser get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
