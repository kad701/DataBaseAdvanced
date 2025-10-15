package com.example;

public class Main {
    public static void main(String[] args) {
        CustomersTable customers = new CustomersTable();
        ProductsTable products = new ProductsTable();
        OrdersTable orders = new OrdersTable();


        // Создание таблиц
//        customers.createTable();
//        products.createTable();
//        orders.createTable();
//        orders.createPartitionsByAmount(); // ← создаёт партиции
//        orders.insert5000000_OrdersBatch(5_000_000);


        // Вставка тестовых данных

//       customers.insert100Customers();
//       products.insert100Products();
//              orders.insert10000000_OrdersBatch(10000000);

        DataBaseService dbService = new DataBaseService();

        // Показать заказ с ID 1 (или любой другой)
        // dbService.showOrder(642913);
       //dbService.getOrdersInDate();

        // dbService.getPricesInDiapason(80,81);
        dbService.getOrdersWithAmountUsingIndex(100,100);
    }
}
