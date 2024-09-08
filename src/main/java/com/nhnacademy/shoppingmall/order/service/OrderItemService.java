package com.nhnacademy.shoppingmall.order.service;

import com.nhnacademy.shoppingmall.order.domain.OrderItem;
import com.nhnacademy.shoppingmall.product.domain.Product;

import java.util.List;

public interface OrderItemService {
    void saveOrderItem(OrderItem orderItem);

    List<OrderItem> getOrderItemsByOrderId(int orderId);

    List<Product> getProductsByOrderId(int orderId);
}
