package com.example;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

class ProductsTable {

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS products (" +
                "product_id SERIAL PRIMARY KEY," +
                "name TEXT," +
                "price NUMERIC(10,2)" +
                ")";

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement()) {

            stmt.executeUpdate(sql);
            System.out.println("Таблица products создана");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void insertProduct(String name, double price) {
        String sql = "INSERT INTO products (name, price) VALUES ('" + name + "', " + price + ")";
        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement()) {

            stmt.executeUpdate(sql);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Новый метод для создания 100 продуктов
    public void insert100Products() {
        for (int i = 1; i <= 100; i++) {
            String name = "Product" + i;
            double price = 10 + i; // просто чтобы были разные цены
            insertProduct(name, price);
        }
        System.out.println("Добавлено 100 продуктов");
    }
}
