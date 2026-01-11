package com.kavic.studor.checkin_service.enums;

/**
 * 申请类型枚举
 */
public enum ApplicationType implements BaseEnum {
    CHECKIN(1, "入住申请"),
    SWAP(2, "调换申请");

    private final int code;
    private final String description;

    ApplicationType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static ApplicationType fromCode(int code) {
        for (ApplicationType type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的申请类型代码: " + code);
    }
}
