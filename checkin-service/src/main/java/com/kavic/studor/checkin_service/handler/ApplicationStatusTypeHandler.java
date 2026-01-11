package com.kavic.studor.checkin_service.handler;

import com.kavic.studor.checkin_service.enums.ApplicationStatus;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * ApplicationStatus枚举类型处理器
 */
public class ApplicationStatusTypeHandler extends BaseTypeHandler<ApplicationStatus> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, ApplicationStatus parameter, JdbcType jdbcType) throws SQLException {
        ps.setInt(i, parameter.getCode());
    }

    @Override
    public ApplicationStatus getNullableResult(ResultSet rs, String columnName) throws SQLException {
        int code = rs.getInt(columnName);
        return rs.wasNull() ? null : ApplicationStatus.fromCode(code);
    }

    @Override
    public ApplicationStatus getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        int code = rs.getInt(columnIndex);
        return rs.wasNull() ? null : ApplicationStatus.fromCode(code);
    }

    @Override
    public ApplicationStatus getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        int code = cs.getInt(columnIndex);
        return cs.wasNull() ? null : ApplicationStatus.fromCode(code);
    }
}
