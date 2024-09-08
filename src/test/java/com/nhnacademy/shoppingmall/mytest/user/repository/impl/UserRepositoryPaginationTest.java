package com.nhnacademy.shoppingmall.mytest.user.repository.impl;

import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDateTime;
import java.util.stream.Stream;

@Slf4j
public class UserRepositoryPaginationTest {
    UserRepository userRepository = new UserRepositoryImpl();
    User testUser;

    @BeforeEach
    void init() {
        DbConnectionThreadLocal.initialize();
        for (int i = 1; i <= 101; i++) {
            User user = new User("user" + i, "User" + i, "12345", "19900505",
                                 i % 2 == 0 ? User.Auth.ROLE_USER : User.Auth.ROLE_ADMIN,
                                 100_0000, LocalDateTime.now(), null
            );
            userRepository.save(user);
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
        long actual = userRepository.totalCountByRole(User.Auth.ROLE_USER);
        Assertions.assertEquals(51, actual);
    }

    @ParameterizedTest(name = "{index} page {0}, rows{1}")
    @MethodSource("paginationArguments")
    void testFindAllByRoleWithPagination(int page, int rows) {
        int pageSize = 10;
        User.Auth role = User.Auth.ROLE_USER;

        Page<User> resultPage = userRepository.findAllByRole(page, pageSize, role);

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
                Arguments.of(6, 1)
        );
    }
}
