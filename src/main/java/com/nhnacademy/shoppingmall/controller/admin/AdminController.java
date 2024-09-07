package com.nhnacademy.shoppingmall.controller.admin;

import com.nhnacademy.shoppingmall.category.repository.impl.CategoryRepositoryImpl;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.repository.impl.ProductRepositoryImpl;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import com.nhnacademy.shoppingmall.product.service.impl.ProductServiceImpl;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

@RequestMapping(value = {"/admin/main.do"})
public class AdminController implements BaseController {
    private final ProductService productService = new ProductServiceImpl(
            new ProductRepositoryImpl(),
            new CategoryRepositoryImpl()
    );

    // 사용자 권한 문제는 Admin filter에서 해결 됨
    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        List<Product> productList = productService.getAllProducts();
        req.setAttribute("productList", productList);

        return "shop/admin/admin_product";
    }
}
