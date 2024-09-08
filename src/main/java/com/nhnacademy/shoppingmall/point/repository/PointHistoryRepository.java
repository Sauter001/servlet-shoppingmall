package com.nhnacademy.shoppingmall.point.repository;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.point.domain.PointHistory;

import java.util.Optional;

public interface PointHistoryRepository {
    int save(PointHistory pointHistory);

    Optional<PointHistory> findByHistoryId(int historyId);

    int countByHistoryId(int historyId);

    long totalCountOfUserId(String userId);

    Page<PointHistory> findAllByUserId(int page, int pageSize, String userId);
}
