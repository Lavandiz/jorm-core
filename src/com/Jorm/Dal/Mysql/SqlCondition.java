package com.Jorm.Dal.Mysql;

import java.util.List;

public class SqlCondition {
    private final SqlExpression expression;
    private final IEntity entity;

    SqlCondition(SqlExpression expression, IEntity entity) {
        this.expression = expression;
        this.entity = entity;
    }

    public SqlExpressionWhere AND(String fieldName) {
        expression.ensureSafeIdentifier(fieldName);
        expression.getSql().append(" AND ");
        return new SqlExpressionWhere(expression, entity, fieldName, true);
    }

    public SqlExpressionWhere OR(String fieldName) {
        expression.ensureSafeIdentifier(fieldName);
        expression.getSql().append(" OR ");
        return new SqlExpressionWhere(expression, entity, fieldName, true);
    }

    public SqlExpressionGroupBy GroupBy(String fieldName) {
        return expression.GroupBy(fieldName);
    }

    public SqlExpressionRun LIMIT(int start, int size) {
        return expression.LIMIT(start, size);
    }

    public SqlExpressionOrderBy OrderBy(String field, String direction) {
        return expression.OrderBy(field, direction);
    }

    public List<IEntity> Run() {
        return expression.Run();
    }
}
