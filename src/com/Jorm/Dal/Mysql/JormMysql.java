package com.Jorm.Dal.Mysql;

import java.util.ArrayList;
import java.util.List;

public class JormMysql {
    private final IEntity entity;
    private final EntityMeta meta;
    private final MysqlDatabaseEngine dbEngine;

    public JormMysql(IEntity entity) {
        this.entity = entity;
        this.meta = EntityMeta.from(entity);
        this.dbEngine = new MysqlDatabaseEngine();
    }

    public int CreateTable() {
        StringBuilder sql = new StringBuilder("CREATE TABLE IF NOT EXISTS ")
                .append(meta.getTableName())
                .append(" (");

        for (FieldMeta field : meta.getPersistableFields()) {
            sql.append(field.getFieldName()).append(' ');
            if (field.isPrimaryKey()) {
                sql.append("BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,");
            } else {
                sql.append(JdbcUtils.sqlTypeFor(field.getFieldType())).append(" NULL,");
            }
        }

        if (!meta.getRelationFields().isEmpty()) {
            for (FieldMeta relation : meta.getRelationFields()) {
                sql.append("INDEX idx_")
                        .append(meta.getTableName())
                        .append('_')
                        .append(relation.getFieldName())
                        .append(" (")
                        .append(relation.getFieldName())
                        .append("),");
            }
        }

        sql.setLength(sql.length() - 1);
        sql.append(')');
        return dbEngine.executeUpdate(sql.toString(), new ArrayList<Object>(), new ArrayList<Class<?>>());
    }

    public long Add() {
        List<FieldMeta> columns = meta.getColumnFields();
        StringBuilder sql = new StringBuilder("INSERT INTO ")
                .append(meta.getTableName())
                .append(" (");
        List<Object> params = new ArrayList<Object>();
        List<Class<?>> paramTypes = new ArrayList<Class<?>>();

        for (FieldMeta column : columns) {
            sql.append(column.getFieldName()).append(',');
            params.add(readValue(column));
            paramTypes.add(column.getFieldType());
        }
        sql.setLength(sql.length() - 1);
        sql.append(") VALUES (");
        for (int i = 0; i < columns.size(); i++) {
            sql.append("?,");
        }
        sql.setLength(sql.length() - 1);
        sql.append(')');

        long generatedId = dbEngine.executeInsert(sql.toString(), params, paramTypes);
        if (generatedId >= 0L) {
            setPrimaryKeyValue(generatedId);
        }
        return generatedId;
    }

    public int Update() {
        Object primaryKeyValue = readValue(meta.getPrimaryKey());
        if (isNullOrZeroPrimaryKey(primaryKeyValue)) {
            Add();
            return 0;
        }

        StringBuilder sql = new StringBuilder("UPDATE ")
                .append(meta.getTableName())
                .append(" SET ");
        List<Object> params = new ArrayList<Object>();
        List<Class<?>> paramTypes = new ArrayList<Class<?>>();

        for (FieldMeta column : meta.getColumnFields()) {
            sql.append(column.getFieldName()).append(" = ?,");
            params.add(readValue(column));
            paramTypes.add(column.getFieldType());
        }
        sql.setLength(sql.length() - 1);
        sql.append(" WHERE ").append(meta.getPrimaryKey().getFieldName()).append(" = ?");
        params.add(primaryKeyValue);
        paramTypes.add(meta.getPrimaryKey().getFieldType());

        return dbEngine.executeUpdate(sql.toString(), params, paramTypes);
    }

    public int Save() {
        Object primaryKeyValue = readValue(meta.getPrimaryKey());
        if (isNullOrZeroPrimaryKey(primaryKeyValue)) {
            Add();
            return 0;
        }

        long count = dbEngine.executeCount(
                "SELECT COUNT(*) FROM " + meta.getTableName() + " WHERE " + meta.getPrimaryKey().getFieldName() + " = ?",
                singletonParams(primaryKeyValue), singletonTypes(meta.getPrimaryKey().getFieldType()));
        if (count == 0L) {
            Add();
            return 0;
        }
        return Update();
    }

    public int Count() {
        long count = dbEngine.executeCount("SELECT COUNT(*) FROM " + meta.getTableName(), new ArrayList<Object>(),
                new ArrayList<Class<?>>());
        return (int) count;
    }

    public SqlExpression SelectAll() {
        return new SqlExpression(entity, "SELECT * FROM " + meta.getTableName());
    }

    public SqlExpression SelectOnly(String... fields) {
        if (fields == null || fields.length == 0) {
            throw new IllegalArgumentException("At least one field name is required.");
        }
        StringBuilder sql = new StringBuilder("SELECT ");
        for (String field : fields) {
            if (field == null || !field.matches("[A-Za-z0-9_.,]+")) {
                throw new IllegalArgumentException("Unsafe SQL identifier: " + field);
            }
            sql.append(field).append(',');
        }
        sql.setLength(sql.length() - 1);
        sql.append(" FROM ").append(meta.getTableName());
        return new SqlExpression(entity, sql.toString());
    }

    private Object readValue(FieldMeta field) {
        try {
            return field.getField().get(entity);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Cannot read field " + field.getFieldName(), e);
        }
    }

    private void setPrimaryKeyValue(long id) {
        try {
            Class<?> type = meta.getPrimaryKey().getFieldType();
            if (type == int.class || type == Integer.class) {
                meta.getPrimaryKey().getField().set(entity, Integer.valueOf((int) id));
            } else {
                meta.getPrimaryKey().getField().set(entity, Long.valueOf(id));
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Cannot set generated id.", e);
        }
    }

    private boolean isNullOrZeroPrimaryKey(Object value) {
        if (value == null) {
            return true;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue() == 0L;
        }
        return false;
    }

    private List<Object> singletonParams(Object value) {
        List<Object> params = new ArrayList<Object>();
        params.add(value);
        return params;
    }

    private List<Class<?>> singletonTypes(Class<?> type) {
        List<Class<?>> types = new ArrayList<Class<?>>();
        types.add(type);
        return types;
    }
}
