package com.kavic.studor.checkin_service.handler;

import com.kavic.studor.checkin_service.enums.RoomType;
import org.apache.ibatis.type.MappedTypes;

/**
 * RoomType枚举处理器
 */
@MappedTypes(RoomType.class)
public class RoomTypeHandler extends BaseEnumTypeHandler<RoomType> {
    
    public RoomTypeHandler() {
        super(RoomType.class);
    }
}
