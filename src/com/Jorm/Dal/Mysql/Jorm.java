package com.Jorm.Dal.Mysql;

/**
 * Bridge class for the default database implementation.
 */
public class Jorm extends JormMysql {
    public Jorm(IEntity entity) {
        super(entity);
    }
}
