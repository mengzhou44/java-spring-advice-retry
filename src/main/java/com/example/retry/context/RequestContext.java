package com.example.retry.context;

public class RequestContext {

    private static final ThreadLocal<String> LOGIN_ID = new ThreadLocal<>();

    public static void setLoginId(String loginId) {
        LOGIN_ID.set(loginId);
    }

    public static String getLoginId() {
        return LOGIN_ID.get();
    }

    public static void clear() {
        LOGIN_ID.remove();
    }
}
