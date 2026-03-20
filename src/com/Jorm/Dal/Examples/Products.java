package com.Jorm.Dal.Examples;

import com.Jorm.Dal.Mysql.IEntity;
import com.Jorm.Dal.Mysql.Jorm;

public class Products implements IEntity {
    public long Id_pm;
    public String productCode_cn;
    public String productName_cn;
    public double salesPrice_cn;
    public Sales productId_cn;
    public Jorm Jorm = new Jorm(this);
}
