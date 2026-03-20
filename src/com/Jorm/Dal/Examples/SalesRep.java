package com.Jorm.Dal.Examples;

import com.Jorm.Dal.Mysql.IEntity;
import com.Jorm.Dal.Mysql.Jorm;

public class SalesRep implements IEntity {
    public long Id_pm;
    public String salesRepName_cn;
    public String salesRepPhone_cn;
    public String salesEmail_cn;
    public String salesAddress_cn;
    public Sales salesRepId_cn;
    public Jorm Jorm = new Jorm(this);
}
