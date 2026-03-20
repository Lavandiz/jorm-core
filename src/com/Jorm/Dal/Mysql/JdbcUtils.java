package com.Jorm.Dal.Mysql;

import java.lang.reflect.Field;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

final class JdbcUtils {
    private JdbcUtils() {
    }

    static String sqlTypeFor(Class<?> type) {
        if (type == int.class || type == Integer.class) {
            return "INT";
        }
        if (type == long.class || type == Long.class) {
            return "BIGINT";
        }
        if (type == short.class || type == Short.class) {
            return "SMALLINT";
        }
        if (type == byte.class || type == Byte.class) {
            return "TINYINT";
        }
        if (type == double.class || type == Double.class) {
            return "DOUBLE";
        }
        if (type == float.class || type == Float.class) {
            return "FLOAT";
        }
        if (type == boolean.class || type == Boolean.class) {
            return "BOOLEAN";
        }
        return "TEXT";
    }

    static void bind(PreparedStatement ps, int index, Object value, Class<?> type) throws SQLException {
        if (value == null) {
            if (type == int.class || type == Integer.class) {
                ps.setNull(index, Types.INTEGER);
            } else if (type == long.class || type == Long.class) {
                ps.setNull(index, Types.BIGINT);
            } else if (type == short.class || type == Short.class) {
                ps.setNull(index, Types.SMALLINT);
            } else if (type == byte.class || type == Byte.class) {
                ps.setNull(index, Types.TINYINT);
            } else if (type == double.class || type == Double.class) {
                ps.setNull(index, Types.DOUBLE);
            } else if (type == float.class || type == Float.class) {
                ps.setNull(index, Types.FLOAT);
            } else if (type == boolean.class || type == Boolean.class) {
                ps.setNull(index, Types.BOOLEAN);
            } else {
                ps.setNull(index, Types.VARCHAR);
            }
            return;
        }

        if (type == int.class || type == Integer.class) {
            ps.setInt(index, ((Number) value).intValue());
        } else if (type == long.class || type == Long.class) {
            ps.setLong(index, ((Number) value).longValue());
        } else if (type == short.class || type == Short.class) {
            ps.setShort(index, ((Number) value).shortValue());
        } else if (type == byte.class || type == Byte.class) {
            ps.setByte(index, ((Number) value).byteValue());
        } else if (type == double.class || type == Double.class) {
            ps.setDouble(index, ((Number) value).doubleValue());
        } else if (type == float.class || type == Float.class) {
            ps.setFloat(index, ((Number) value).floatValue());
        } else if (type == boolean.class || type == Boolean.class) {
            ps.setBoolean(index, ((Boolean) value).booleanValue());
        } else {
            ps.setString(index, String.valueOf(value));
        }
    }

    static void setFieldValue(Object instance, Field field, ResultSet rs, String columnLabel) throws SQLException, IllegalAccessException {
        Class<?> type = field.getType();
        if (type == int.class || type == Integer.class) {
            int value = rs.getInt(columnLabel);
            if (type == Integer.class && rs.wasNull()) {
                field.set(instance, null);
            } else {
                field.setInt(instance, value);
            }
        } else if (type == long.class || type == Long.class) {
            long value = rs.getLong(columnLabel);
            if (type == Long.class && rs.wasNull()) {
                field.set(instance, null);
            } else {
                field.setLong(instance, value);
            }
        } else if (type == short.class || type == Short.class) {
            short value = rs.getShort(columnLabel);
            if (type == Short.class && rs.wasNull()) {
                field.set(instance, null);
            } else {
                field.setShort(instance, value);
            }
        } else if (type == byte.class || type == Byte.class) {
            byte value = rs.getByte(columnLabel);
            if (type == Byte.class && rs.wasNull()) {
                field.set(instance, null);
            } else {
                field.setByte(instance, value);
            }
        } else if (type == double.class || type == Double.class) {
            double value = rs.getDouble(columnLabel);
            if (type == Double.class && rs.wasNull()) {
                field.set(instance, null);
            } else {
                field.setDouble(instance, value);
            }
        } else if (type == float.class || type == Float.class) {
            float value = rs.getFloat(columnLabel);
            if (type == Float.class && rs.wasNull()) {
                field.set(instance, null);
            } else {
                field.setFloat(instance, value);
            }
        } else if (type == boolean.class || type == Boolean.class) {
            boolean value = rs.getBoolean(columnLabel);
            if (type == Boolean.class && rs.wasNull()) {
                field.set(instance, null);
            } else {
                field.setBoolean(instance, value);
            }
        } else {
            field.set(instance, rs.getString(columnLabel));
        }
    }
}
