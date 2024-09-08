package com.nhnacademy.shoppingmall.user.service.impl;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.exception.UserAlreadyExistsException;
import com.nhnacademy.shoppingmall.user.exception.UserNotFoundException;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import com.nhnacademy.shoppingmall.user.service.UserService;

import java.time.LocalDateTime;
import java.util.Optional;

public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User getUser(String userId) {
        Optional<User> userOptional = userRepository.findById(userId);

        return userOptional.orElse(null);
    }

    @Override
    public void saveUser(User user) {
        // 회원등록
        if (userRepository.countByUserId(user.getUserId()) > 0) {
            throw new UserAlreadyExistsException(user.getUserId());
        }

        userRepository.save(user);
    }

    @Override
    public void updateUser(User user) {
        // 회원수정
        if (userRepository.countByUserId(user.getUserId()) == 0) {
            throw new UserNotFoundException(user.getUserId());
        }

        userRepository.update(user);
    }

    @Override
    public void deleteUser(String userId) {
        // 회원삭제
        if (userRepository.countByUserId(userId) == 0) {
            throw new UserNotFoundException(userId);
        }

        userRepository.deleteByUserId(userId);
    }

    @Override
    public User doLogin(String userId, String userPassword) {
        // 로그인 구현, userId, userPassword로 일치하는 회원 조회
        Optional<User> userOptional = userRepository.findByUserIdAndUserPassword(userId, userPassword);

        if (userOptional.isPresent()) {
            // 당일 처음 접속인 경우 10000 포인트 지급
            User user = userOptional.get();
            LocalDateTime now = LocalDateTime.now();

            if (user.getLatestLoginAt().toLocalDate().isBefore(now.toLocalDate())) {
                user.setUserPoint(user.getUserPoint() + 10000);
                userRepository.update(user);
            }
            userRepository.updateLatestLoginAtByUserId(userId, now);
            return userOptional.get();
        } else {
            throw new UserNotFoundException(userId);
        }
    }

    @Override
    public Page<User> findAllByRole(int page, int pageSize, User.Auth auth) {
        // page size는 1 이상이어야 함
        if (pageSize < 1) {
            throw new IllegalArgumentException("page 크기는 1 이상이어야 합니다: " + pageSize);
        }

        return userRepository.findAllByRole(page, pageSize, auth);
    }
}
