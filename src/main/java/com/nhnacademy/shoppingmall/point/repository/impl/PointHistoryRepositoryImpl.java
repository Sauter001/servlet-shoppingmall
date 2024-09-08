package com.nhnacademy.shoppingmall.point.repository.impl;

import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.point.domain.PointHistory;
import com.nhnacademy.shoppingmall.point.repository.PointHistoryRepository;

import java.sql.*;
import java.util.Optional;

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
        return Optional.empty();
    }

    @Override
    public long totalCount() {
        return 0;
    }

    @Override
    public Page<PointHistory> findAllByUserId(int page, int pageSize, String userId) {
        return null;
    }
}
