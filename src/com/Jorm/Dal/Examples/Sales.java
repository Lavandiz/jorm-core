package com.Jorm.Dal.Examples;

import com.Jorm.Dal.Mysql.IEntity;
import com.Jorm.Dal.Mysql.Jorm;

public class Sales implements IEntity {
    public long Id_pm;
    public long salesRepId_cn;
    public long customerId_cn;
    public long productId_cn;
    public double salesAmount_cn;
    public double balance_cn;
    public String date_cn;
    public Jorm Jorm = new Jorm(this);
}
