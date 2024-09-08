package com.nhnacademy.shoppingmall.point.repository.impl;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.point.domain.PointHistory;
import com.nhnacademy.shoppingmall.point.repository.PointHistoryRepository;

import java.util.Optional;

public class PointHistoryRepositoryImpl implements PointHistoryRepository {
    @Override
    public int save(PointHistory pointHistory) {
        return 0;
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
