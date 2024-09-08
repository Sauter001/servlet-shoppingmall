package com.nhnacademy.shoppingmall.mytest.user.service.impl;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import com.nhnacademy.shoppingmall.user.service.UserService;
import com.nhnacademy.shoppingmall.user.service.impl.UserServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.times;

@Slf4j
@ExtendWith(MockitoExtension.class)
public class UserServicePaginationTest {
    private UserRepository userRepository = Mockito.mock(UserRepository.class);
    private UserService userService;

    @BeforeEach
    void init() {
        userService = new UserServiceImpl(userRepository);
    }

    @Test
    void findAllByRole() {
        int page = 1;
        int pageSize = 10;
        User.Auth role = User.Auth.ROLE_USER;

        User user1 = new User("user1", "User1", "123", "19900505", role, 100_000, LocalDateTime.now(), null);
        User user2 = new User("user2", "User2", "123", "19910505", role, 200_000, LocalDateTime.now(), null);

        List<User> users = List.of(user1, user2);
        Page<User> mockPage = new Page<>(users, 2);
        Mockito.when(userRepository.findAllByRole(page, pageSize, role)).thenReturn(mockPage);

        Page<User> result = userService.findAllByRole(page, pageSize, role);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(2, result.getTotalCount());
        Assertions.assertEquals(2, result.getContent().size());
        Mockito.verify(userRepository, times(1)).findAllByRole(page, pageSize, role);
    }

    @Test
    void findAllByRole_empty() {
        int page = 1;
        int pageSize = 10;
        User.Auth role = User.Auth.ROLE_USER;
        Page<User> mockPage = new Page<>(Collections.emptyList(), 100);
        Mockito.when(userRepository.findAllByRole(page, pageSize, role)).thenReturn(mockPage);

        Page<User> result = userService.findAllByRole(page, pageSize, role);
        Assertions.assertNotNull(result);
        Assertions.assertEquals(100, result.getTotalCount());
        Mockito.verify(userRepository, times(1)).findAllByRole(page, pageSize, role);
    }
}
