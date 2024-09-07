package com.nhnacademy.shoppingmall.cart.domain;

import com.nhnacademy.shoppingmall.cart.exception.CartItemAlreadyExistsException;
import com.nhnacademy.shoppingmall.product.domain.Product;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Cart {
    private final List<CartItem> cartItemList;

    public Cart() {
        this.cartItemList = new ArrayList<>();
    }

    public List<CartItem> getCartItemList() {
        return cartItemList;
    }

    public void addProduct(Product product, int quantity) {
        // 이미 있는 제품이면 추가 안 함
        for (CartItem item : cartItemList) {
            if (item.getProduct().equals(product)) {
                throw new CartItemAlreadyExistsException(product);
            }
        }

        // 장바구니에 없으면 추가
        CartItem cartItem = new CartItem(product, quantity);
        cartItemList.add(cartItem);
    }

    // 장바구니에서 상품 삭제
    public void deleteProduct(Product product) {
        cartItemList.removeIf(item -> item.getProduct().equals(product));
    }

    // 장바구니 초기화
    public void clear() {
        cartItemList.clear();
    }

    public static Cart getCartFromSession(HttpServletRequest req) {
        HttpSession session = req.getSession(true); // session에 장바구니 지정
        Cart cart = null;

        // session에 장바구니가 없으면 추가
        if (Objects.isNull(session.getAttribute("cart"))) {
            cart = new Cart();
            session.setAttribute("cart", cart);
        } else {
            cart = (Cart) session.getAttribute("cart");
        }

        return cart;
    }
}
