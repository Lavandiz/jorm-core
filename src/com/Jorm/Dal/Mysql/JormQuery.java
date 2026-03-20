package com.Jorm.Dal.Mysql;

public class JormQuery extends JormQueryDal {
    public JormQuery(IQuery projectionTemplate, IEntity... entities) {
        super(projectionTemplate, entities);
    }
}
