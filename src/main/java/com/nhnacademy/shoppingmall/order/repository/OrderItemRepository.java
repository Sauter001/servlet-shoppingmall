package com.nhnacademy.shoppingmall.order.repository;

import com.nhnacademy.shoppingmall.order.domain.OrderItem;
import com.nhnacademy.shoppingmall.product.domain.Product;

import java.util.List;

public interface OrderItemRepository {
    int save(OrderItem orderItem);

    List<OrderItem> findOrderItemsByOrderId(int orderId);

    List<Product> findProductsByOrderId(int orderId);

    int countByOrderAndProductId(int orderId, int productId);
}
