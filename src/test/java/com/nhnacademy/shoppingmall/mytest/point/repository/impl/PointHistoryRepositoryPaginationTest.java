package com.nhnacademy.shoppingmall.mytest.point.repository.impl;

import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.point.domain.PointHistory;
import com.nhnacademy.shoppingmall.point.repository.PointHistoryRepository;
import com.nhnacademy.shoppingmall.point.repository.impl.PointHistoryRepositoryImpl;
import com.nhnacademy.shoppingmall.user.domain.User;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDateTime;
import java.util.stream.Stream;

public class PointHistoryRepositoryPaginationTest {
    PointHistoryRepository pointHistoryRepository = new PointHistoryRepositoryImpl();
    PointHistory pointHistory;

    @BeforeEach
    void init() {
        DbConnectionThreadLocal.initialize();
        for (int i = 1; i <= 101; i++) {
            PointHistory pointHistory = new PointHistory(
                    0, "user", 100, "적립", LocalDateTime.now()
            );
            pointHistoryRepository.save(pointHistory);
        }
    }

    @AfterEach
    void tearDown() {
        DbConnectionThreadLocal.setSqlError(true);
        DbConnectionThreadLocal.reset();
    }

    @Test
    @DisplayName("전체 로우 수")
    void totalCount() {
        long actual = pointHistoryRepository.totalCountOfUserId("user");
        Assertions.assertEquals(101, actual);
    }

    @ParameterizedTest(name = "{index} page {0}, rows{1}")
    @MethodSource("paginationArguments")
    void testFindAllByRoleWithPagination(int page, int rows) {
        int pageSize = 10;

        Page<PointHistory> resultPage = pointHistoryRepository.findAllByUserId(page, pageSize, "user");

        Assertions.assertNotNull(resultPage);
        Assertions.assertEquals(rows, resultPage.getContent().size()); // 예상된 아이템 수 확인
        Assertions.assertTrue(resultPage.getTotalCount() > 0); // 총 데이터 수 확인
    }

    private static Stream<? extends Arguments> paginationArguments() {
        return Stream.of(
                Arguments.of(1, 10),
                Arguments.of(2, 10),
                Arguments.of(3, 10),
                Arguments.of(4, 10),
                Arguments.of(5, 10),
                Arguments.of(6, 10),
                Arguments.of(7, 10),
                Arguments.of(8, 10),
                Arguments.of(9, 10),
                Arguments.of(10, 10),
                Arguments.of(11, 1)
        );
    }
}
