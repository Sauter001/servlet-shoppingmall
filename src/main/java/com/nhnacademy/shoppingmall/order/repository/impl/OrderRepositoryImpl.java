package com.nhnacademy.shoppingmall.order.repository.impl;

import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
public class OrderRepositoryImpl implements OrderRepository {
    @Override
    public int save(Order order) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO orders(user_id, order_date, total_amount, address, address_detail) " +
                        "VALUES (?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
        )) {
            preparedStatement.setString(1, order.getUserId());
            preparedStatement.setTimestamp(2, Timestamp.valueOf(order.getOrderDate()));
            preparedStatement.setInt(3, order.getTotalAmount());
            preparedStatement.setString(4, order.getAddress());
            preparedStatement.setString(5, order.getAddressDetail());

            int rows = preparedStatement.executeUpdate();
            if (rows == 0) {
                throw new SQLException("주문 생성 실패. 0개 행 반환");
            }

            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generateId = generatedKeys.getInt(1);
                    order.setOrderId(generateId);
                } else {
                    throw new SQLException("주문 생성 실패. ID 가져오지 못함");
                }
            }
            return rows;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Order> findOrderByOrderId(int orderId) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT * FROM orders WHERE order_id = ?"
        )) {
            preparedStatement.setInt(1, orderId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    Order order = new Order(
                            resultSet.getInt(1),
                            resultSet.getString(2),
                            resultSet.getTimestamp(3).toLocalDateTime(),
                            resultSet.getInt(4),
                            resultSet.getString(5),
                            resultSet.getString(6)
                    );
                    return Optional.of(order);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    @Override
    public List<Order> findOrdersByUserId(String userId) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT o.order_id, o.user_id, o.order_date, o.total_amount, o.address, o.address_detail " +
                        "FROM orders o JOIN users u ON o.user_id = u.user_id " +
                        "WHERE o.user_id = ?"
        )) {
            List<Order> orders = new ArrayList<>();
            preparedStatement.setString(1, userId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    Order order = new Order(
                            resultSet.getInt(1),
                            resultSet.getString(2),
                            resultSet.getTimestamp(3).toLocalDateTime(),
                            resultSet.getInt(4),
                            resultSet.getString(5),
                            resultSet.getString(6)
                    );
                    orders.add(order);
                }
            }

            return orders;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int countByOrderId(int orderId) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        int count = 0;

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT COUNT(*) " +
                        "FROM orders " +
                        "WHERE order_id = ?"
        )) {
            preparedStatement.setInt(1, orderId);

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

    @Override
    public long totalCountOfUserId(String userId) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT COUNT(*) FROM orders WHERE user_id = ?"
        )) {
            preparedStatement.setString(1, userId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return 0L;
    }

    @Override
    public Page<Order> findAllOrdersByUserId(int page, int pageSize, String userId) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        long totalCount = totalCountOfUserId(userId);

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT * FROM orders WHERE user_id = ? " +
                        "ORDER BY order_date DESC " +
                        "LIMIT ?, ?"
        )) {
            preparedStatement.setString(1, userId);
            preparedStatement.setInt(2, (page - 1) * pageSize);
            preparedStatement.setInt(3, pageSize);

            List<Order> orders = new ArrayList<>();
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    Order order = new Order(
                            resultSet.getInt(1),
                            resultSet.getString(2),
                            resultSet.getTimestamp(3).toLocalDateTime(),
                            resultSet.getInt(4),
                            resultSet.getString(5),
                            resultSet.getString(6)
                    );
                    orders.add(order);
                }
            }
            log.debug("Orders: {}", orders);
            return new Page<>(orders, totalCount);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
