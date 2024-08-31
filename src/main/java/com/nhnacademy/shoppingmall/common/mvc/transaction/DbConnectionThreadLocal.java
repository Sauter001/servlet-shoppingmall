package com.nhnacademy.shoppingmall.common.mvc.transaction;

import com.nhnacademy.shoppingmall.common.util.DbUtils;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;

@Slf4j
public class DbConnectionThreadLocal {
    private static final ThreadLocal<Connection> connectionThreadLocal = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> sqlErrorThreadLocal = ThreadLocal.withInitial(() -> false);

    public static void initialize() {
        try {
            // connection pool에서 connectionThreadLocal에 connection을 할당합니다.
            // 이를 통해 각 thread가 동기화 필요 없이 독립적으로 연결을 가짐
            Connection connection = DbUtils.getDataSource().getConnection();
            connectionThreadLocal.set(connection);
            // connectiond의 Isolation level을 READ_COMMITED를 설정 합니다.
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);

            // auto commit 을 false로 설정합니다.
            connection.setAutoCommit(false);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static Connection getConnection() {
        return connectionThreadLocal.get();
    }

    public static boolean getSqlError() {
        return sqlErrorThreadLocal.get();
    }

    public static void setSqlError(boolean sqlError) {
        sqlErrorThreadLocal.set(sqlError);
    }

    public static void reset() {
        Connection connection = getConnection();
        // 사용이 완료된 connection은 close를 호출하여 connection pool에 반환합니다.
        if (Objects.nonNull(connection)) {
            try {
                // getSqlError() 에러가 존재하면 rollback 합니다.
                // getSqlError() 에러가 존재하지 않다면 commit 합니다
                if (getSqlError()) {
                    getConnection().rollback();
                } else {
                    getConnection().commit();
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            } finally {
                // 현제 사용하고 있는 connection을 재 사용할 수 없도록 connectionThreadLocal을 초기화 합니다.
                try {
                    connection.close();
                    connectionThreadLocal.remove();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }
}
