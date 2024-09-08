package com.nhnacademy.shoppingmall.user.repository.impl;

import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
public class UserRepositoryImpl implements UserRepository {

    @Override
    public Optional<User> findByUserIdAndUserPassword(String userId, String userPassword) {
        /*
          회원의 아이디와 비밀번호를 이용해서 조회하는 코드 입니다.(로그인)
          SQL Injection이 발생 코드 -> SQL Injection이 발생하지 않도록 수정.
         */
        Connection connection = DbConnectionThreadLocal.getConnection();
        String sql = "select user_id, user_name, user_password, user_birth, user_auth, user_point, created_at, " +
                "latest_login_at from users where user_id = ? and user_password = ?";

        log.debug("sql: {}", sql);

        try (PreparedStatement psmt = connection.prepareStatement(sql);) {
            psmt.setString(1, userId);
            psmt.setString(2, userPassword);
            try (ResultSet rs = psmt.executeQuery();) {
                if (rs.next()) {
                    User user = new User(
                            rs.getString("user_id"),
                            rs.getString("user_name"),
                            rs.getString("user_password"),
                            rs.getString("user_birth"),
                            User.Auth.valueOf(rs.getString("user_auth")),
                            rs.getInt("user_point"),
                            Objects.nonNull(rs.getTimestamp("created_at")) ?
                                    rs.getTimestamp("created_at").toLocalDateTime() : null,
                            Objects.nonNull(rs.getTimestamp("latest_login_at")) ?
                                    rs.getTimestamp("latest_login_at").toLocalDateTime() : null
                    );
                    return Optional.of(user);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    @Override
    public Optional<User> findById(String userId) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT * FROM users WHERE user_id = ?"
        )) {
            preparedStatement.setString(1, userId);

            try (ResultSet rs = preparedStatement.executeQuery();) {
                if (rs.next()) {
                    User user = new User(
                            rs.getString("user_id"),
                            rs.getString("user_name"),
                            rs.getString("user_password"),
                            rs.getString("user_birth"),
                            User.Auth.valueOf(rs.getString("user_auth")),
                            rs.getInt("user_point"),
                            Objects.nonNull(rs.getTimestamp("created_at")) ?
                                    rs.getTimestamp("created_at").toLocalDateTime() : null,
                            Objects.nonNull(rs.getTimestamp("latest_login_at")) ?
                                    rs.getTimestamp("latest_login_at").toLocalDateTime() : null
                    );
                    return Optional.of(user);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    @Override
    public int save(User user) {
        // 회원등록, executeUpdate()을 반환합니다.
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO users VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
        )) {
            preparedStatement.setString(1, user.getUserId());
            preparedStatement.setString(2, user.getUserName());
            preparedStatement.setString(3, user.getUserPassword());
            preparedStatement.setString(4, user.getUserBirth());
            preparedStatement.setString(5, user.getUserAuth().name());
            preparedStatement.setInt(6, user.getUserPoint());
            preparedStatement.setTimestamp(7, Timestamp.valueOf(user.getCreatedAt()));
            preparedStatement.setTimestamp(8, Objects.isNull(user.getLatestLoginAt()) ? null :
                    Timestamp.valueOf(user.getLatestLoginAt()));

            return preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int deleteByUserId(String userId) {
        // executeUpdate()을 반환합니다.
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM users WHERE user_id = ?"
        )) {
            preparedStatement.setString(1, userId);
            return preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int update(User user) {
        // executeUpdate()을 반환합니다.
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE users " +
                        "SET user_name = ?, user_password = ?, user_birth = ?, user_auth = ?, user_point = ? " +
                        "WHERE user_id = ?"
        )) {
            preparedStatement.setString(1, user.getUserName());
            preparedStatement.setString(2, user.getUserPassword());
            preparedStatement.setString(3, user.getUserBirth());
            preparedStatement.setString(4, user.getUserAuth().name());
            preparedStatement.setInt(5, user.getUserPoint());
            preparedStatement.setString(6, user.getUserId());
            return preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int updateLatestLoginAtByUserId(String userId, LocalDateTime latestLoginAt) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE users SET latest_login_at = ? WHERE user_id = ?"
        )) {
            preparedStatement.setTimestamp(1, Timestamp.valueOf(latestLoginAt));
            preparedStatement.setString(2, userId);
            return preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public int countByUserId(String userId) {
        int count = 0;
        // userId와 일치하는 회원의 count를 반환합니다.
        Connection connection = DbConnectionThreadLocal.getConnection();
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT COUNT(*) cnt FROM users WHERE  user_id = ?"
        )) {
            preparedStatement.setString(1, userId);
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
    public long totalCountByRole(User.Auth auth) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT COUNT(*) FROM users WHERE user_auth = ?"
        )) {
            preparedStatement.setString(1, auth.name());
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
    public Page<User> findAllByRole(int page, int pageSize, User.Auth auth) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        long totalCount = totalCountByRole(auth);

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT * FROM users WHERE user_auth = ? " +
                        "ORDER BY created_at DESC " +
                        "LIMIT ?, ?"
        )) {
            preparedStatement.setString(1, auth.name());
            preparedStatement.setInt(2, (page - 1) * pageSize);
            preparedStatement.setInt(3, pageSize);

            List<User> users = new ArrayList<>();
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    User user = new User(
                            resultSet.getString(1),
                            resultSet.getString(2),
                            resultSet.getString(3),
                            resultSet.getString(4),
                            User.Auth.valueOf(resultSet.getString(5)),
                            resultSet.getInt(6),
                            resultSet.getTimestamp(7).toLocalDateTime(),
                            Objects.isNull(resultSet.getTimestamp(8)) ? null :
                                    resultSet.getTimestamp(8).toLocalDateTime()
                    );
                    users.add(user);
                }
            }
            log.debug("Point History: {}", users);
            return new Page<>(users, totalCount);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
