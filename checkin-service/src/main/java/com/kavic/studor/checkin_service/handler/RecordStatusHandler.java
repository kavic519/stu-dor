package com.kavic.studor.checkin_service.handler;

import com.kavic.studor.checkin_service.enums.RecordStatus;
import org.apache.ibatis.type.MappedTypes;

/**
 * RecordStatus枚举处理器
 */
@MappedTypes(RecordStatus.class)
public class RecordStatusHandler extends BaseEnumTypeHandler<RecordStatus> {
    
    public RecordStatusHandler() {
        super(RecordStatus.class);
    }
}
