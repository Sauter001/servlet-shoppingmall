package com.nhnacademy.shoppingmall.order.repository.impl;

import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.order.domain.OrderItem;
import com.nhnacademy.shoppingmall.order.repository.OrderItemRepository;
import com.nhnacademy.shoppingmall.product.domain.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderItemRepositoryImpl implements OrderItemRepository {
    @Override
    public int save(OrderItem orderItem) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        // Auto increment X
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO ordered_items VALUES (?, ?, ?, ?)"
        )) {
            preparedStatement.setInt(1, orderItem.getOrderId());
            preparedStatement.setInt(2, orderItem.getOrderItemId());
            preparedStatement.setInt(3, orderItem.getQuantity());
            preparedStatement.setInt(4, orderItem.getPrice());

            return preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<OrderItem> findOrderItemsByOrderId(int orderId) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT oi.order_id, oi.ordered_item_id, oi.quantity, oi.price " +
                        "FROM orders o JOIN ordered_items oi ON o.order_id = oi.order_id " +
                        "WHERE o.order_id = ?"
        )) {
            List<OrderItem> orderItems = new ArrayList<>();
            preparedStatement.setInt(1, orderId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    OrderItem orderItem = new OrderItem(
                            resultSet.getInt(1),
                            resultSet.getInt(2),
                            resultSet.getInt(3),
                            resultSet.getInt(4)
                    );
                    orderItems.add(orderItem);
                }
            }

            return orderItems;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Product> findProductsByOrderId(int orderId) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT p.product_id, p.price, p.name, p.description, p.thumbnail_img, p.detail_img " +
                        "FROM ordered_items o JOIN products p ON o.ordered_item_id = p.product_id " +
                        "WHERE o.order_id = ?"
        )) {
            preparedStatement.setInt(1, orderId);
            List<Product> productList = new ArrayList<>();

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    Product product = new Product(
                            resultSet.getInt(1),
                            resultSet.getInt(2),
                            resultSet.getString(3),
                            resultSet.getString(4),
                            resultSet.getString(5),
                            resultSet.getString(6)
                    );

                    productList.add(product);
                }
            }
            return productList;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int countByOrderAndProductId(int orderId, int productId) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        int count  = 0;

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT COUNT(*) " +
                        "FROM ordered_items " +
                        "WHERE order_id = ? AND ordered_item_id = ?"
        )) {
            preparedStatement.setInt(1, orderId);
            preparedStatement.setInt(2, productId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    count = resultSet.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return count;
    }
}
