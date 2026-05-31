package com.campus.parttime.common;

/**
 * 用户角色枚举
 */
public enum RoleEnum {
    STUDENT("student"),
    BUSINESS("business"),
    ADMIN("admin");

    private final String value;

    RoleEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
