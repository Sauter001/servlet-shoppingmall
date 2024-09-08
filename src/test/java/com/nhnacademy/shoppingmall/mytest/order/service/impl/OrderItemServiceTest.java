package com.nhnacademy.shoppingmall.mytest.order.service.impl;

import com.nhnacademy.shoppingmall.order.domain.OrderItem;
import com.nhnacademy.shoppingmall.order.exception.OrderItemAlreadyExistException;
import com.nhnacademy.shoppingmall.order.exception.OrderNotFoundException;
import com.nhnacademy.shoppingmall.order.repository.OrderItemRepository;
import com.nhnacademy.shoppingmall.order.repository.OrderRepository;
import com.nhnacademy.shoppingmall.order.service.OrderItemService;
import com.nhnacademy.shoppingmall.order.service.impl.OrderItemServiceImpl;
import com.nhnacademy.shoppingmall.product.domain.Product;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

@Slf4j
@ExtendWith(MockitoExtension.class)
public class OrderItemServiceTest {
    OrderItemRepository orderItemRepository = Mockito.mock(OrderItemRepository.class);
    OrderRepository orderRepository = Mockito.mock(OrderRepository.class);
    OrderItemService orderItemService;

    @BeforeEach
    void init() {
        orderItemService = new OrderItemServiceImpl(orderItemRepository, orderRepository);
    }

    @Test
    void saveOrderItem() {
        OrderItem orderItem = new OrderItem(1, 1, 2, 1000);
        when(orderItemRepository.countByOrderAndProductId(1, 1)).thenReturn(0);
        when(orderItemRepository.save(orderItem)).thenReturn(1);

        orderItemService.saveOrderItem(orderItem);

        Mockito.verify(orderItemRepository, times(1)).countByOrderAndProductId(anyInt(), anyInt());
        Mockito.verify(orderItemRepository, times(1)).save(orderItem);
    }

    @Test
    void saveOrderItem_notFound() {
        OrderItem orderItem = new OrderItem(1, 1, 2, 1000);
        when(orderItemRepository.countByOrderAndProductId(1, 1)).thenReturn(1);

        Assertions.assertThrows(OrderItemAlreadyExistException.class, () -> orderItemService.saveOrderItem(orderItem));
        Mockito.verify(orderItemRepository, times(1)).countByOrderAndProductId(anyInt(), anyInt());
    }

    @Test
    void saveOrderItem_negQuantity() {
        OrderItem orderItem = new OrderItem(1, 1, -10, 1000);
        when(orderItemRepository.countByOrderAndProductId(1, 1)).thenReturn(0);

        Throwable throwable = Assertions.assertThrows(
                RuntimeException.class,
                () -> orderItemService.saveOrderItem(orderItem)
        );
        log.debug("error: {}", throwable.getMessage());
        Mockito.verify(orderItemRepository, times(1)).countByOrderAndProductId(anyInt(), anyInt());
    }

    @Test
    void saveOrderItem_negPrice() {
        OrderItem orderItem = new OrderItem(1, 1, 10, -1000);
        when(orderItemRepository.countByOrderAndProductId(1, 1)).thenReturn(0);

        Throwable throwable = Assertions.assertThrows(
                RuntimeException.class,
                () -> orderItemService.saveOrderItem(orderItem)
        );
        log.debug("error: {}", throwable.getMessage());
        Mockito.verify(orderItemRepository, times(1)).countByOrderAndProductId(anyInt(), anyInt());
    }

    @Test
    void findOrderItemsByOrderId() {
        int orderId = 1;
        List<OrderItem> orderItems = List.of(new OrderItem(1, 1, 2, 100));
        when(orderRepository.countByOrderId(orderId)).thenReturn(1);
        when(orderItemRepository.findOrderItemsByOrderId(orderId)).thenReturn(orderItems);

        List<OrderItem> result = orderItemService.getOrderItemsByOrderId(orderId);

        Assertions.assertEquals(orderItems, result);
    }

    @Test
    void findOrderItemsByOrderId_notFound() {
        int orderId = 999;

        when(orderRepository.countByOrderId(orderId)).thenReturn(0);

        Assertions.assertThrows(OrderNotFoundException.class, () -> orderItemService.getOrderItemsByOrderId(orderId));
    }

    @Test
    void getProductsByOrderId() {
        int orderId = 1;
        List<Product> products = List.of(new Product(1, 100, "상품", null, null, "product.jpg"));
        when(orderRepository.countByOrderId(orderId)).thenReturn(1);
        when(orderItemRepository.findProductsByOrderId(orderId)).thenReturn(products);

        List<Product> result = orderItemService.getProductsByOrderId(orderId);

        Assertions.assertEquals(products, result);
    }

    @Test
    void getProductsByOrderId_OrderNotFound() {
        int orderId = 999;

        when(orderRepository.countByOrderId(orderId)).thenReturn(0);

        Assertions.assertThrows(OrderNotFoundException.class, () -> orderItemService.getProductsByOrderId(orderId));
    }
}
