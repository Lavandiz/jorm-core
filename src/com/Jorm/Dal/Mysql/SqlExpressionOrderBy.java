package com.Jorm.Dal.Mysql;

import java.util.List;

public class SqlExpressionOrderBy {
    private final SqlExpression expression;

    SqlExpressionOrderBy(SqlExpression expression) {
        this.expression = expression;
    }

    public SqlExpressionRun LIMIT(int start, int size) {
        return expression.LIMIT(start, size);
    }

    public List<IEntity> Run() {
        return expression.Run();
    }
}
