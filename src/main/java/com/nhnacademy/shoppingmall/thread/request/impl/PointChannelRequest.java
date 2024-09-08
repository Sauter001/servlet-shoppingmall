package com.nhnacademy.shoppingmall.thread.request.impl;

import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.point.domain.PointHistory;
import com.nhnacademy.shoppingmall.point.repository.impl.PointHistoryRepositoryImpl;
import com.nhnacademy.shoppingmall.point.service.PointHistoryService;
import com.nhnacademy.shoppingmall.point.service.impl.PointHistoryServiceImpl;
import com.nhnacademy.shoppingmall.thread.request.ChannelRequest;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import com.nhnacademy.shoppingmall.user.service.UserService;
import com.nhnacademy.shoppingmall.user.service.impl.UserServiceImpl;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

@Slf4j
public class PointChannelRequest extends ChannelRequest {
    private final String userId;
    private final int amount;
    private final UserService userService = new UserServiceImpl(new UserRepositoryImpl());
    private final PointHistoryService pointHistoryService =
            new PointHistoryServiceImpl(new PointHistoryRepositoryImpl(), new UserRepositoryImpl());

    public PointChannelRequest(String userId, int amount) {
        this.userId = userId;
        this.amount = amount;
    }

    @Override
    public void execute() {
        DbConnectionThreadLocal.initialize();
        // 포인트 적립 구현, connection은 point적립이 완료되면 반납합니다.

        log.debug("pointChannel execute");
        try {
            User user = userService.getUser(userId);

            if (amount > 0) {
                // 포인트 적립값이 양수인 경우
                int accumulatedPoint = (int) (amount * 0.1);
                user.setUserPoint(user.getUserPoint() + accumulatedPoint); // 10% 적립
                userService.updateUser(user);

                // point history 기록
                PointHistory history = new PointHistory(0, userId, accumulatedPoint, "적립", LocalDateTime.now());
                pointHistoryService.savePointHistory(history);
            } else {
                // 사용한 point history 기록
                PointHistory history = new PointHistory(0, userId, amount, "사용", LocalDateTime.now());
                pointHistoryService.savePointHistory(history);
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        }

        DbConnectionThreadLocal.reset();
    }
}
