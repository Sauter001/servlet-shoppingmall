package com.nhnacademy.shoppingmall.point.repository.impl;

import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.point.domain.PointHistory;
import com.nhnacademy.shoppingmall.point.repository.PointHistoryRepository;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
public class PointHistoryRepositoryImpl implements PointHistoryRepository {
    @Override
    public int save(PointHistory pointHistory) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO point_history(user_id, amount, description, record_date) " +
                        "VALUES (?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
        )) {
            preparedStatement.setString(1, pointHistory.getUserId());
            preparedStatement.setInt(2, pointHistory.getAmount());
            preparedStatement.setString(3, pointHistory.getDescription());
            preparedStatement.setTimestamp(4, Timestamp.valueOf(pointHistory.getRecordDate()));

            int rows = preparedStatement.executeUpdate();
            if (rows == 0) {
                throw new SQLException("적립 내역 생성 실패. 0개 행 반환");
            }

            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generateId = generatedKeys.getInt(1);
                    pointHistory.setHistoryId(generateId);
                } else {
                    throw new SQLException("적립 내역 생성 실패. ID 가져오지 못함");
                }
            }
            return rows;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<PointHistory> findByHistoryId(int historyId) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT * FROM point_history WHERE history_id = ?"
        )) {
            preparedStatement.setInt(1, historyId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    PointHistory history = new PointHistory(
                            resultSet.getInt(1),
                            resultSet.getString(2),
                            resultSet.getInt(3),
                            resultSet.getString(4),
                            resultSet.getTimestamp(5).toLocalDateTime()
                    );
                    return Optional.of(history);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    @Override
    public int countByHistoryId(int historyId) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        int count = 0;

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT COUNT(*) " +
                        "FROM point_history " +
                        "WHERE history_id = ?"
        )) {
            preparedStatement.setInt(1, historyId);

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
                "SELECT COUNT(*) FROM point_history WHERE user_id = ?"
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
    public Page<PointHistory> findAllByUserId(int page, int pageSize, String userId) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        long totalCount = totalCountOfUserId(userId);

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT * FROM point_history WHERE user_id = ? " +
                        "ORDER BY record_date DESC " +
                        "LIMIT ?, ?"
        )) {
            preparedStatement.setString(1, userId);
            preparedStatement.setInt(2, (page - 1) * pageSize);
            preparedStatement.setInt(3, pageSize);

            List<PointHistory> pointHistories = new ArrayList<>();
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    PointHistory pointHistory = new PointHistory(
                            resultSet.getInt(1),
                            resultSet.getString(2),
                            resultSet.getInt(3),
                            resultSet.getString(4),
                            resultSet.getTimestamp(5).toLocalDateTime()
                    );
                    pointHistories.add(pointHistory);
                }
            }
            log.debug("Point History: {}", pointHistories);
            return new Page<>(pointHistories, totalCount);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
