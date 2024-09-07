package com.nhnacademy.shoppingmall.controller.product;

import com.nhnacademy.shoppingmall.cart.domain.Cart;
import com.nhnacademy.shoppingmall.cart.exception.CartItemAlreadyExistsException;
import com.nhnacademy.shoppingmall.category.repository.impl.CategoryRepositoryImpl;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.repository.impl.ProductRepositoryImpl;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import com.nhnacademy.shoppingmall.product.service.impl.ProductServiceImpl;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.Objects;

@Slf4j
@RequestMapping(method = RequestMapping.Method.POST, value = "/add/cart.do")
public class AddCartController implements BaseController {
    ProductService productService = new ProductServiceImpl(new ProductRepositoryImpl(), new CategoryRepositoryImpl());

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        // 장바구니가 없으면 새로 생성
        Cart cart = Cart.getCartFromSession(req); // session에 장바구니 지정

        int productId = Integer.parseInt(req.getParameter("product_id"));
        int quantity = Integer.parseInt(req.getParameter("quantity"));
        Product product = productService.getProduct(productId);
        try {
            cart.addProduct(product, quantity);
        } catch (CartItemAlreadyExistsException e) {
            // 이미 담은 상품인 경우 alert 위한 속성 설정 후 상품 정보 페이지로 이동
            return "redirect:/product.do?id=" + productId + "&is_exist=" + 1; // alert 위한 is_exist 파라미터 추가
        }

        return "redirect:/cart.do";
    }
}
