package com.Jorm.Dal.Mysql;

import java.util.List;

public class SqlExpressionGroupBy {
    private final SqlExpression expression;

    SqlExpressionGroupBy(SqlExpression expression) {
        this.expression = expression;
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
