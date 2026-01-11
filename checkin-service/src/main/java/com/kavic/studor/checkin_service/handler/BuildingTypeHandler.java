package com.kavic.studor.checkin_service.handler;

import com.kavic.studor.checkin_service.enums.BuildingType;
import org.apache.ibatis.type.MappedTypes;

/**
 * BuildingType枚举处理器
 */
@MappedTypes(BuildingType.class)
public class BuildingTypeHandler extends BaseEnumTypeHandler<BuildingType> {
    
    public BuildingTypeHandler() {
        super(BuildingType.class);
    }
}
