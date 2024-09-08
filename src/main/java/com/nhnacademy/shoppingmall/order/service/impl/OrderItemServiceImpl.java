package com.nhnacademy.shoppingmall.order.service.impl;

import com.nhnacademy.shoppingmall.order.domain.OrderItem;
import com.nhnacademy.shoppingmall.order.exception.OrderItemAlreadyExistException;
import com.nhnacademy.shoppingmall.order.exception.OrderNotFoundException;
import com.nhnacademy.shoppingmall.order.repository.OrderItemRepository;
import com.nhnacademy.shoppingmall.order.repository.OrderRepository;
import com.nhnacademy.shoppingmall.order.service.OrderItemService;
import com.nhnacademy.shoppingmall.product.domain.Product;

import java.util.List;

public class OrderItemServiceImpl implements OrderItemService {
    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;

    public OrderItemServiceImpl(OrderItemRepository orderItemRepository, OrderRepository orderRepository) {
        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    public void saveOrderItem(OrderItem orderItem) {
        if (orderItemRepository.countByOrderAndProductId(orderItem.getOrderId(), orderItem.getOrderItemId()) == 1) {
            throw new OrderItemAlreadyExistException(orderItem.getOrderId());
        }

        if (orderItem.getQuantity() < 1) {
            throw new RuntimeException("상품은 적어도 하나가 있어야 합니다.");
        }

        if (orderItem.getPrice() < 0) {
            throw new RuntimeException("상품 가격은 0 이상이어야 합니다.");
        }

        orderItemRepository.save(orderItem);
    }

    @Override
    public List<OrderItem> getOrderItemsByOrderId(int orderId) {
        if (orderRepository.countByOrderId(orderId) == 0) {
            throw new OrderNotFoundException(orderId);
        }

        return orderItemRepository.findOrderItemsByOrderId(orderId);
    }

    @Override
    public List<Product> getProductsByOrderId(int orderId) {
        if (orderRepository.countByOrderId(orderId) == 0) {
            throw new OrderNotFoundException(orderId);
        }

        return orderItemRepository.findProductsByOrderId(orderId);
    }
}
