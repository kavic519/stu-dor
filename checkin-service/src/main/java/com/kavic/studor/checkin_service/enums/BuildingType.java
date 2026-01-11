package com.kavic.studor.checkin_service.enums;

/**
 * 楼宇类型枚举
 */
public enum BuildingType implements BaseEnum {
    MALE(1, "男生楼"),
    FEMALE(2, "女生楼");

    private final int code;
    private final String description;

    BuildingType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static BuildingType fromCode(int code) {
        for (BuildingType type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的楼宇类型代码: " + code);
    }
}
