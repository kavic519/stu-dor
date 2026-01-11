package com.kavic.studor.checkin_service.handler;

import com.kavic.studor.checkin_service.enums.ApplicationType;
import org.apache.ibatis.type.MappedTypes;

/**
 * ApplicationType枚举处理器
 */
@MappedTypes(ApplicationType.class)
public class ApplicationTypeHandler extends BaseEnumTypeHandler<ApplicationType> {
    
    public ApplicationTypeHandler() {
        super(ApplicationType.class);
    }
}
