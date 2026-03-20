package com.Jorm.Dal;

import java.util.List;

import com.Jorm.Dal.Examples.AllSales;
import com.Jorm.Dal.Examples.Customers;
import com.Jorm.Dal.Examples.Products;
import com.Jorm.Dal.Examples.Sales;
import com.Jorm.Dal.Examples.SalesRep;
import com.Jorm.Dal.Mysql.IEntity;
import com.Jorm.Dal.Mysql.IQuery;
import com.Jorm.Dal.Mysql.JormConfig;

public class Main {
    public static void main(String[] args) {
        JormConfig.configure("jdbc:mysql://localhost:3306/chat?serverTimezone=UTC", "root", "YourPassword");

        Customers customer = new Customers();
        Products product = new Products();
        Sales sale = new Sales();
        SalesRep rep = new SalesRep();

        customer.Jorm.CreateTable();
        product.Jorm.CreateTable();
        sale.Jorm.CreateTable();
        rep.Jorm.CreateTable();

        customer.customerName_cn = "Kemal";
        customer.customerPhone_cn = "07556190000";
        customer.customerAddress_cn = "London - United Kingdom";
        customer.Jorm.Save();

        List<IEntity> customers = customer.Jorm.SelectAll()
                .WHERE("customerName_cn")
                .LIKE("Kem%")
                .OrderBy("Id_pm", "ASC")
                .LIMIT(0, 10)
                .Run();

        for (IEntity item : customers) {
            Customers row = (Customers) item;
            System.out.println(row.Id_pm + " - " + row.customerName_cn);
        }

        AllSales allSales = new AllSales();
        List<IQuery> salesRows = allSales.jormQuery.SelectAll();
        for (IQuery item : salesRows) {
            AllSales row = (AllSales) item;
            System.out.println("Sale ID: " + row.sales.Id_pm + " | Customer: " + row.customer.customerName_cn);
        }
    }
}
