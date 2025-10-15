package com.example;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DataBaseService {

    public void showOrder(int orderId) {
        String sql = "SELECT o.order_id, o.customer_id, o.product_id, o.created_at, o.amount, o.status, " +
                "c.name AS customer_name, c.email AS customer_email, " +
                "p.name AS product_name, p.price AS product_price " +
                "FROM orders o " +
                "LEFT JOIN customers c ON o.customer_id = c.customer_id " +
                "LEFT JOIN products p ON o.product_id = p.product_id " +
                "WHERE o.order_id = " + orderId;

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                System.out.println("Order ID: " + rs.getInt("order_id"));
                System.out.println("Customer: " + rs.getString("customer_name") + " (" + rs.getString("customer_email") + ")");
                System.out.println("Product: " + rs.getString("product_name") + " | Price: " + rs.getDouble("product_price"));
                System.out.println("Amount: " + rs.getDouble("amount"));
                System.out.println("Status: " + rs.getString("status"));
                System.out.println("Created At: " + rs.getTimestamp("created_at"));
            } else {
                System.out.println("Заказ с ID " + orderId + " не найден.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void getOrdersInDate() {
        String sql = "SELECT o.order_id, c.name AS customer_name, c.email AS customer_email, " +
                "p.name AS product_name, p.price AS product_price, o.amount " +
                "FROM orders o " +
                "JOIN customers c ON o.customer_id = c.customer_id " +
                "JOIN products p ON o.product_id = p.product_id " +
                "WHERE o.created_at BETWEEN '2020-10-11' AND '2021-10-20'";

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (!rs.isBeforeFirst()) {
                System.out.println("Заказы за указанный диапазон не найдены.");
                return;
            }

            while (rs.next()) {
                System.out.println("Order ID: " + rs.getInt("order_id"));
                System.out.println("Customer: " + rs.getString("customer_name") + " (" + rs.getString("customer_email") + ")");
                System.out.println("Product: " + rs.getString("product_name") + " | Price: " + rs.getDouble("product_price"));
                System.out.println("Amount: " + rs.getDouble("amount"));
                System.out.println("----------");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

// Получения цены заказа из диапазона цен, ЗАПРОС БЕЗ ОПТИМИЗАЦИИ
    public void getPricesInDiapason(int a,int b) {
        String sql = " EXPLAIN ANALYZE SELECT o.order_id, c.name AS customer_name, p.name AS product_name, p.price " +
                "FROM orders o " +
                "JOIN customers c ON o.customer_id = c.customer_id " +
                "JOIN products p ON o.product_id = p.product_id " +
                "WHERE p.price BETWEEN "+a+" AND "+b;

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (!rs.isBeforeFirst()) {
                System.out.println("Заказы с ценой 80-81 не найдены.");
                return;
            }

            while (rs.next()) {
                System.out.println(rs.getString(1)); // каждая строка — часть плана выполнения
//                System.out.println("Order ID: " + rs.getInt("order_id"));
//                System.out.println("Customer: " + rs.getString("customer_name"));
//                System.out.println("Product: " + rs.getString("product_name"));
//                System.out.println("Price: " + rs.getDouble("price"));
//                System.out.println("----------");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

// Получения количесто заказа из диапазона заказов, ЗАПРОС БЕЗ ОПТИМИЗАЦИИ

    public void getOrdersWithAmountUsingIndex(int targetAmountMin, int targetAmountMax) {
        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement()) {

            // 1️⃣ Отключаем Seq Scan, чтобы PostgreSQL точно использовал индекс
            // stmt.execute("SET enable_seqscan = off;");

            // 2️⃣ Выполняем EXPLAIN ANALYZE для проверки плана
            String sqlExplain = "EXPLAIN ANALYZE SELECT * FROM orders WHERE amount between  " +
                    targetAmountMin + " AND  " + targetAmountMax;
            try (ResultSet rs = stmt.executeQuery(sqlExplain)) {
                System.out.println("=== План выполнения ===");
                while (rs.next()) {
                    System.out.println(rs.getString(1));
                }
            }

            // 3️⃣ Реальный SELECT с индексом
            String sql = "SELECT * FROM orders WHERE amount > " + targetAmountMin +
                    " AND amount < " + targetAmountMax + " LIMIT 100"; // лимит для теста
            try (ResultSet rs2 = stmt.executeQuery(sql)) {
                System.out.println("=== Результаты выборки ===");
                while (rs2.next()) {
                    System.out.println("Order ID: " + rs2.getInt("order_id") +
                            ", Amount: " + rs2.getDouble("amount"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    // Получения количесто заказа из диапазона заказов, ЗАПРОС с ОПТИМИЗАЦИЕЙ  с создание индекса по amount



}
