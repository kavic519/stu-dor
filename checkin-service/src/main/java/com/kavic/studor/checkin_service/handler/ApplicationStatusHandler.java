package com.kavic.studor.checkin_service.handler;

import com.kavic.studor.checkin_service.enums.ApplicationStatus;
import org.apache.ibatis.type.MappedTypes;

/**
 * ApplicationStatus枚举处理器
 */
@MappedTypes(ApplicationStatus.class)
public class ApplicationStatusHandler extends BaseEnumTypeHandler<ApplicationStatus> {
    
    public ApplicationStatusHandler() {
        super(ApplicationStatus.class);
    }
}
