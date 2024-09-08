package com.nhnacademy.shoppingmall.controller.order;

import com.nhnacademy.shoppingmall.address.domain.Address;
import com.nhnacademy.shoppingmall.address.exception.AddressNotFoundException;
import com.nhnacademy.shoppingmall.address.repository.impl.AddressRepositoryImpl;
import com.nhnacademy.shoppingmall.address.service.AddressService;
import com.nhnacademy.shoppingmall.address.service.impl.AddressServiceImpl;
import com.nhnacademy.shoppingmall.cart.domain.Cart;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.domain.OrderItem;
import com.nhnacademy.shoppingmall.order.exception.NotEnoughAmountException;
import com.nhnacademy.shoppingmall.order.repository.impl.OrderItemRepositoryImpl;
import com.nhnacademy.shoppingmall.order.repository.impl.OrderRepositoryImpl;
import com.nhnacademy.shoppingmall.order.service.OrderItemService;
import com.nhnacademy.shoppingmall.order.service.OrderService;
import com.nhnacademy.shoppingmall.order.service.impl.OrderItemServiceImpl;
import com.nhnacademy.shoppingmall.order.service.impl.OrderServiceImpl;
import com.nhnacademy.shoppingmall.thread.channel.RequestChannel;
import com.nhnacademy.shoppingmall.thread.request.impl.PointChannelRequest;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import com.nhnacademy.shoppingmall.user.service.UserService;
import com.nhnacademy.shoppingmall.user.service.impl.UserServiceImpl;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.Objects;

@Slf4j
@RequestMapping(method = RequestMapping.Method.POST, value = "/order.do")
public class AddOrderController implements BaseController {
    private final OrderService orderService = new OrderServiceImpl(new OrderRepositoryImpl(), new UserRepositoryImpl());
    private final OrderItemService orderItemService = new OrderItemServiceImpl(
            new OrderItemRepositoryImpl(),
            new OrderRepositoryImpl()
    );
    private final AddressService addressService = new AddressServiceImpl(
            new AddressRepositoryImpl(),
            new UserRepositoryImpl()
    );
    private final UserService userService = new UserServiceImpl(new UserRepositoryImpl());

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        // 로그인을 하지 않은 경우 로그인 창으로 이동
        if (Objects.isNull(req.getSession().getAttribute("user_id"))) {
            return "redirect:/login.do?islogin=0";
        }

        try {
            HttpSession session = req.getSession(false);
            String userId = (String) session.getAttribute("user_id");
            int selectedAddressId = Integer.parseInt(req.getParameter("address_id"));

            // 주소 정보
            Address address = addressService.getAddress(selectedAddressId);
            if (Objects.isNull(address)) {
                // 주소 정보가 없는 경우 예외
                throw new AddressNotFoundException(0);
            }

            // 주문 정보
            int totalAmount = Integer.parseInt(req.getParameter("total_amount")); // 총 구매 금액
            if (totalAmount <= 0) {
                // 총 결제 금액이 0 이하인 경우 예외
                throw new NotEnoughAmountException(totalAmount);
            }

            // 구매 금액이 내 포인트보다 큰 경우 장바구니 창으로 이동 후 alert용 parameter 설정
            User user = userService.getUser(userId);
            if (user.getUserPoint() < totalAmount) {
                log.debug("user point: {} < price: {}", user.getUserPoint(), totalAmount);
                return "redirect:/cart.do?is_failed=1";
            }

            // 주문 저장
            Order order = new Order(
                    0,
                    userId,
                    LocalDateTime.now(),
                    totalAmount,
                    address.getAddress(),
                    address.getAddressDetail()
            );
            orderService.saveOrder(order);

            // 주문 아이템 집계
            int productIndex = 0;
            while (Objects.nonNull(req.getParameter("product_" + productIndex))) {
                int productId = Integer.parseInt(req.getParameter("product_" + productIndex));
                int quantity = Integer.parseInt(req.getParameter("product_" + productId + "_quantity"));
                int price = Integer.parseInt(req.getParameter("product_" + productId + "_price"));

                OrderItem orderItem = new OrderItem(order.getOrderId(), productId, quantity, price);
                orderItemService.saveOrderItem(orderItem);

                productIndex++;
            }

            // 포인트 사용 적용
            user.setUserPoint(user.getUserPoint() - totalAmount);
            userService.updateUser(user);

            // 포인트 적립 수행
            RequestChannel requestChannel = (RequestChannel) req.getServletContext().getAttribute("request_channel");
            requestChannel.addRequest(new PointChannelRequest(userId, -totalAmount));
            requestChannel.addRequest(new PointChannelRequest(userId, totalAmount));

            // 주문 처리 후 장바구니 초기화
            if (Objects.nonNull(session.getAttribute("cart"))) {
                Cart cart = (Cart) session.getAttribute("cart");
                cart.clear();
                session.setAttribute("cart", cart);
            }

            // 처리 후 주문 확인을 위한 마이 페이지로 이동
            return "redirect:/mypage/profile.do?id=" + userId;
        } catch (Exception e) {
            DbConnectionThreadLocal.setSqlError(true);
            throw new RuntimeException("주문 실패");
        }
    }
}
