package com.kavic.studor.checkin_service.enums;

/**
 * 住宿记录状态枚举
 */
public enum RecordStatus implements BaseEnum {
    ACTIVE(1, "在住"),
    CHECKED_OUT(2, "已退宿");

    private final int code;
    private final String description;

    RecordStatus(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static RecordStatus fromCode(int code) {
        for (RecordStatus status : values()) {
            if (status.getCode() == code) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的记录状态代码: " + code);
    }
}
