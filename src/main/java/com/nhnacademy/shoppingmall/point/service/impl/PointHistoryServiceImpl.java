package com.nhnacademy.shoppingmall.point.service.impl;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.point.domain.PointHistory;
import com.nhnacademy.shoppingmall.point.repository.PointHistoryRepository;
import com.nhnacademy.shoppingmall.point.service.PointHistoryService;

public class PointHistoryServiceImpl implements PointHistoryService {
    private final PointHistoryRepository pointHistoryRepository;

    public PointHistoryServiceImpl(PointHistoryRepository pointHistoryRepository) {
        this.pointHistoryRepository = pointHistoryRepository;
    }

    @Override
    public void savePointHistory(PointHistory pointHistory) {
        pointHistoryRepository.save(pointHistory);
    }

    @Override
    public PointHistory getPointHistoryById(int historyId) {
        return null;
    }

    @Override
    public Page<PointHistory> getPageOfHistory(int page, int pageSize, String userId) {
        return null;
    }
}
