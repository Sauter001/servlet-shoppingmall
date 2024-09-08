package com.nhnacademy.shoppingmall.controller.mypage;

import com.nhnacademy.shoppingmall.address.domain.Address;
import com.nhnacademy.shoppingmall.address.repository.impl.AddressRepositoryImpl;
import com.nhnacademy.shoppingmall.address.service.AddressService;
import com.nhnacademy.shoppingmall.address.service.impl.AddressServiceImpl;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.common.util.PageUtil;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.domain.OrderItem;
import com.nhnacademy.shoppingmall.order.repository.impl.OrderItemRepositoryImpl;
import com.nhnacademy.shoppingmall.order.repository.impl.OrderRepositoryImpl;
import com.nhnacademy.shoppingmall.order.service.OrderItemService;
import com.nhnacademy.shoppingmall.order.service.OrderService;
import com.nhnacademy.shoppingmall.order.service.impl.OrderItemServiceImpl;
import com.nhnacademy.shoppingmall.order.service.impl.OrderServiceImpl;
import com.nhnacademy.shoppingmall.point.domain.PointHistory;
import com.nhnacademy.shoppingmall.point.repository.impl.PointHistoryRepositoryImpl;
import com.nhnacademy.shoppingmall.point.service.PointHistoryService;
import com.nhnacademy.shoppingmall.point.service.impl.PointHistoryServiceImpl;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import com.nhnacademy.shoppingmall.user.service.UserService;
import com.nhnacademy.shoppingmall.user.service.impl.UserServiceImpl;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RequestMapping(value = "/mypage/profile.do")
public class MyPageController implements BaseController {
    private static final int ORDER_PAGE_SIZE = 3;
    private final UserService userService = new UserServiceImpl(new UserRepositoryImpl());
    private final AddressService addressService = new AddressServiceImpl(
            new AddressRepositoryImpl(),
            new UserRepositoryImpl()
    );
    private final PointHistoryService pointHistoryService =
            new PointHistoryServiceImpl(new PointHistoryRepositoryImpl(), new UserRepositoryImpl());
    private final OrderService orderService = new OrderServiceImpl(new OrderRepositoryImpl(), new UserRepositoryImpl());
    private final OrderItemService orderItemService = new OrderItemServiceImpl(
            new OrderItemRepositoryImpl(),
            new OrderRepositoryImpl()
    );

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        String id = req.getParameter("id");

        // parameter가 없으면 main 화면으로 이동
        if (Objects.isNull(id)) {
            return "redirect:/index.do";
        }

        User user = userService.getUser(id);
        String formattedLatestLoginAt = user.getLatestLoginAt().format(
                DateTimeFormatter.ofPattern("yyyy년 MM월 dd일 HH시 mm분 ss초")
        );
        List<Address> addressList = addressService.getAddressesByUserId(user.getUserId());

        // 포인트 적립 정보
        int pointPage = 1;
        int orderPage = 1;
        if (Objects.nonNull(req.getParameter("point_page"))) {
            pointPage = Integer.parseInt(req.getParameter("point_page"));
        }
        if (Objects.nonNull(req.getParameter("order_page"))) {
            orderPage = Integer.parseInt(req.getParameter("order_page"));
        }

        Page<PointHistory> pointHistoryPages = pointHistoryService.getPageOfHistory(
                pointPage,
                PageUtil.PAGE_SIZE,
                user.getUserId()
        );
        Page<Order> orderPages = orderService.findAllByUserId(orderPage, ORDER_PAGE_SIZE, user.getUserId());
        int totalPointPages = PageUtil.getPagesByTotalCount(pointHistoryPages.getTotalCount());
        int totalOrderPages = PageUtil.getPagesByTotalCount(orderPages.getTotalCount(), ORDER_PAGE_SIZE);

        // 각 주문의 상품 정보 가져오기
        Map<Integer, List<Product>> orderProductMap = new HashMap<>();
        Map<Integer, List<OrderItem>> orderItemMap = new HashMap<>();
        for (Order order : orderPages.getContent()) {
            List<Product> products = orderItemService.getProductsByOrderId(order.getOrderId());
            List<OrderItem> orderItems = orderItemService.getOrderItemsByOrderId(order.getOrderId());
            orderProductMap.put(order.getOrderId(), products);
            orderItemMap.put(order.getOrderId(), orderItems);
        }

        req.setAttribute("user", user);
        req.setAttribute("latestLoginAt", formattedLatestLoginAt);
        req.setAttribute("addressList", addressList);
        req.setAttribute("pointHistoryList", pointHistoryPages.getContent());
        req.setAttribute("totalPointPages", totalPointPages);
        req.setAttribute("orderList", orderPages.getContent());
        req.setAttribute("totalOrderPages", totalOrderPages);
        req.setAttribute("orderProductMap", orderProductMap);
        req.setAttribute("orderItemMap", orderItemMap);

        return "/mypage/profile";
    }
}
