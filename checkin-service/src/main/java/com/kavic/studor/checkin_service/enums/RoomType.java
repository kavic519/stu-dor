package com.kavic.studor.checkin_service.enums;

/**
 * 房间类型枚举
 */
public enum RoomType implements BaseEnum {
    FOUR_PERSON(1, "四人间"),
    SIX_PERSON(2, "六人间"),
    EIGHT_PERSON(3, "八人间");

    private final int code;
    private final String description;

    RoomType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static RoomType fromCode(int code) {
        for (RoomType type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的房间类型代码: " + code);
    }
}
