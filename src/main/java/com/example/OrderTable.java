package com.example;

import java.sql.*;
import java.util.concurrent.ThreadLocalRandom;

class OrdersTable {

    //  Создание партиционированной таблицы
    public void createTable() {
        String dropOld = "DROP TABLE IF EXISTS orders CASCADE;";

        //  Создаём партиционированную таблицу без PRIMARY KEY и UNIQUE
        String sqlMain = """
                    CREATE TABLE IF NOT EXISTS orders (
                        order_id SERIAL,
                        customer_id INT,
                        product_id INT,
                        created_at TIMESTAMP NOT NULL,
                        amount NUMERIC(10,2),
                        status TEXT
                    ) PARTITION BY RANGE (amount);
                """;

        String[] partitions = {
                "CREATE TABLE IF NOT EXISTS orders_0_10   PARTITION OF orders FOR VALUES FROM (0) TO (10);",
                "CREATE TABLE IF NOT EXISTS orders_10_50  PARTITION OF orders FOR VALUES FROM (10) TO (50);",
                "CREATE TABLE IF NOT EXISTS orders_50_100 PARTITION OF orders FOR VALUES FROM (50) TO (100);",
                "CREATE TABLE IF NOT EXISTS orders_100_500 PARTITION OF orders FOR VALUES FROM (100) TO (500);",
                "CREATE TABLE IF NOT EXISTS orders_500_max PARTITION OF orders FOR VALUES FROM (500) TO (MAXVALUE);"
        };

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement()) {

            stmt.execute(dropOld);
            stmt.execute(sqlMain);

            for (String part : partitions) {
                stmt.execute(part);
            }

            // Просто индекс (без UNIQUE, иначе будет ошибка)
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_orders_order_id ON orders(order_id);");

            //  Индекс по amount для быстрого поиска по диапазонам
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_orders_amount ON orders(amount);");

            System.out.println("✅ Партиционированная таблица 'orders' успешно создана с индексами!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    //  Вставка заказов с батчами и случайными датами
    public void insert10000000_OrdersBatch(int totalOrders) {
        String sql = """
                    INSERT INTO orders (customer_id, product_id, created_at, amount, status)
                    VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            con.setAutoCommit(false);

            int rand = ThreadLocalRandom.current().nextInt(16);
            long lastSecond = System.currentTimeMillis() / 1000;

            long startMillis = Timestamp.valueOf("2010-01-01 00:00:00").getTime();
            long endMillis = Timestamp.valueOf("2023-12-31 23:59:59").getTime();

            for (int i = 1; i <= totalOrders; i++) {

                long currentSecond = System.currentTimeMillis() / 1000;
                if (currentSecond != lastSecond) {
                    rand = ThreadLocalRandom.current().nextInt(16);
                    lastSecond = currentSecond;
                }

                int customerId = (i % (100 + rand)) + 1;
                int productId = (i % (100 + rand)) + 1;
                double amount = 10 + (i % 600) + rand; // 🟢 ❺ Расширил диапазон для попадания в разные партиции
                String status = switch (i % 3) {
                    case 0 -> "NEW";
                    case 1 -> "SHIPPED";
                    default -> "DELIVERED";
                };

                long randomMillis = ThreadLocalRandom.current().nextLong(startMillis, endMillis + 1);
                Timestamp randomTimestamp = new Timestamp(randomMillis);

                ps.setInt(1, customerId);
                ps.setInt(2, productId);
                ps.setTimestamp(3, randomTimestamp);
                ps.setDouble(4, amount);
                ps.setString(5, status);

                ps.addBatch();

                if (i % 10_000 == 0) {
                    ps.executeBatch();
                    con.commit();
                    System.out.println("Добавлено " + i + " заказов...");
                }
            }

            ps.executeBatch();
            con.commit();
            System.out.println("✅ Все " + totalOrders + " заказов добавлены в партиции по amount!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
