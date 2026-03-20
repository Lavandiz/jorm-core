package com.Jorm.Dal.Mysql;

import java.util.List;

public class SqlExpressionRun {
    private final SqlExpression expression;

    SqlExpressionRun(SqlExpression expression) {
        this.expression = expression;
    }

    public List<IEntity> Run() {
        return expression.Run();
    }
}
