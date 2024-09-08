package com.nhnacademy.shoppingmall.point.service.impl;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.point.domain.PointHistory;
import com.nhnacademy.shoppingmall.point.repository.PointHistoryRepository;
import com.nhnacademy.shoppingmall.point.service.PointHistoryService;
import com.nhnacademy.shoppingmall.user.exception.UserNotFoundException;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;

public class PointHistoryServiceImpl implements PointHistoryService {
    private final PointHistoryRepository pointHistoryRepository;
    private final UserRepository userRepository;

    public PointHistoryServiceImpl(PointHistoryRepository pointHistoryRepository, UserRepository userRepository) {
        this.pointHistoryRepository = pointHistoryRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void savePointHistory(PointHistory pointHistory) {
        pointHistoryRepository.save(pointHistory);
    }

    @Override
    public PointHistory getPointHistoryById(int historyId) {
        return pointHistoryRepository.findByHistoryId(historyId).orElse(null);
    }

    @Override
    public Page<PointHistory> getPageOfHistory(int page, int pageSize, String userId) {
        // page size는 1 이상이어야 함
        if (pageSize < 1) {
            throw new IllegalArgumentException("page 크기는 1 이상이어야 합니다: " + pageSize);
        }

        if (userRepository.countByUserId(userId) == 0) {
            throw new UserNotFoundException(userId);
        }

        return pointHistoryRepository.findAllByUserId(page, pageSize, userId);
    }
}
