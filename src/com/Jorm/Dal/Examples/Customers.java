package com.Jorm.Dal.Examples;

import com.Jorm.Dal.Mysql.IEntity;
import com.Jorm.Dal.Mysql.Jorm;

public class Customers implements IEntity {
    public long Id_pm;
    public String customerName_cn;
    public String customerPhone_cn;
    public String customerAddress_cn;
    public Sales customerId_cn;
    public Jorm Jorm = new Jorm(this);
}
