package com.Jorm.Dal.Mysql;

import java.util.ArrayList;
import java.util.List;

public class SqlExpression {
    private final IEntity entity;
    private final MysqlDatabaseEngine dbEngine;
    private StringBuilder sql;
    private final List<Object> params;
    private final List<Class<?>> paramTypes;

    public SqlExpression(IEntity entity, String baseSql) {
        this.entity = entity;
        this.dbEngine = new MysqlDatabaseEngine();
        this.sql = new StringBuilder(baseSql);
        this.params = new ArrayList<Object>();
        this.paramTypes = new ArrayList<Class<?>>();
    }

    SqlExpression(IEntity entity, StringBuilder sql, List<Object> params, List<Class<?>> paramTypes) {
        this.entity = entity;
        this.dbEngine = new MysqlDatabaseEngine();
        this.sql = sql;
        this.params = params;
        this.paramTypes = paramTypes;
    }

    public SqlExpressionWhere WHERE(String fieldName) {
        ensureSafeIdentifier(fieldName);
        return new SqlExpressionWhere(this, this.entity, fieldName, false);
    }

    public SqlExpressionOrderBy OrderBy(String field, String direction) {
        ensureSafeIdentifier(field);
        String dir = direction == null ? "ASC" : direction.trim().toUpperCase();
        if (!("ASC".equals(dir) || "DESC".equals(dir))) {
            throw new IllegalArgumentException("Order direction must be ASC or DESC.");
        }
        sql.append(" ORDER BY ").append(field).append(' ').append(dir);
        return new SqlExpressionOrderBy(this);
    }

    public SqlExpressionGroupBy GroupBy(String fieldName) {
        ensureSafeIdentifier(fieldName);
        sql.append(" GROUP BY ").append(fieldName);
        return new SqlExpressionGroupBy(this);
    }

    public SqlExpressionRun LIMIT(int start, int size) {
        sql.append(" LIMIT ?, ?");
        params.add(Integer.valueOf(start));
        paramTypes.add(Integer.class);
        params.add(Integer.valueOf(size));
        paramTypes.add(Integer.class);
        return new SqlExpressionRun(this);
    }

    public List<IEntity> Run() {
        @SuppressWarnings("unchecked")
        Class<? extends IEntity> entityType = (Class<? extends IEntity>) entity.getClass();
        return new ArrayList<IEntity>(dbEngine.executeEntityQuery(sql.toString(), params, paramTypes, entityType));
    }

    StringBuilder getSql() {
        return sql;
    }

    List<Object> getParams() {
        return params;
    }

    List<Class<?>> getParamTypes() {
        return paramTypes;
    }

    IEntity getEntity() {
        return entity;
    }

    void ensureSafeIdentifier(String value) {
        if (value == null || !value.matches("[A-Za-z0-9_.,]+")) {
            throw new IllegalArgumentException("Unsafe SQL identifier: " + value);
        }
    }
}
