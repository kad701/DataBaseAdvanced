package com.example;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class CustomersTable {

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS customers (" +
                "customer_id SERIAL PRIMARY KEY," +
                "name TEXT," +
                "email TEXT" +
                ")";

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement()) {

            stmt.executeUpdate(sql);
            System.out.println("Таблица customers создана");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void insertCustomer(String name, String email) {
        String sql = "INSERT INTO customers (name, email) VALUES ('" + name + "', '" + email + "')";
        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement()) {

            stmt.executeUpdate(sql);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Новый метод для создания 100 клиентов
    public void insert100Customers() {
        for (int i = 1; i <= 100; i++) {
            String name = "Customer" + i;
            String email = "customer" + i + "@example.com";
            insertCustomer(name, email);
        }
        System.out.println("Добавлено 100 клиентов");
    }
}
