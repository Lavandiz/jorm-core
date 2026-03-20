package com.Jorm.Dal.Examples;

import com.Jorm.Dal.Mysql.IQuery;
import com.Jorm.Dal.Mysql.JormQuery;

public class AllSales implements IQuery {
    public Sales sales = new Sales();
    public Customers customer = new Customers();
    public Products products = new Products();
    public SalesRep salesrep = new SalesRep();
    public JormQuery jormQuery = new JormQuery(this, customer, products, salesrep, sales);
}
