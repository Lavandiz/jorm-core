package com.Jorm.Dal.Mysql;

import java.util.List;

public class JormQueryWhere {
    private final JormQueryDal query;
    private final String qualifiedField;
    private final StringBuilder sql;

    JormQueryWhere(JormQueryDal query, String qualifiedField) {
        this.query = query;
        this.qualifiedField = qualifiedField;
        this.sql = new StringBuilder(query.getBaseSql());
        if (query.getBaseSql().toUpperCase().contains(" WHERE ")) {
            this.sql.append(" AND ");
        } else {
            this.sql.append(" WHERE ");
        }
    }

    public <T extends IQuery> List<T> Equal(Object value) {
        return execute(WhereOperator.EQUAL, value);
    }

    public <T extends IQuery> List<T> NotEqual(Object value) {
        return execute(WhereOperator.NOT_EQUAL, value);
    }

    public <T extends IQuery> List<T> GreaterThan(Object value) {
        return execute(WhereOperator.GREATER_THAN, value);
    }

    public <T extends IQuery> List<T> LessThan(Object value) {
        return execute(WhereOperator.LESS_THAN, value);
    }

    public <T extends IQuery> List<T> GreaterThanOrEqualTo(Object value) {
        return execute(WhereOperator.GREATER_THAN_OR_EQUAL, value);
    }

    public <T extends IQuery> List<T> LessThanOrEqualTo(Object value) {
        return execute(WhereOperator.LESS_THAN_OR_EQUAL, value);
    }

    public <T extends IQuery> List<T> LIKE(Object value) {
        return execute(WhereOperator.LIKE, value);
    }

    private <T extends IQuery> List<T> execute(WhereOperator operator, Object value) {
        sql.append('(').append(qualifiedField).append(' ').append(operator.getSql()).append(" ?)");
        query.getParams().add(value);
        query.getParamTypes().add(value == null ? String.class : value.getClass());
        MysqlDatabaseEngine dbEngine = new MysqlDatabaseEngine();
        @SuppressWarnings("unchecked")
        Class<T> projectionType = (Class<T>) query.getProjectionTemplate().getClass();
        return dbEngine.executeProjectionQuery(sql.toString(), query.getParams(), query.getParamTypes(), projectionType,
                query.getEntities());
    }
}
