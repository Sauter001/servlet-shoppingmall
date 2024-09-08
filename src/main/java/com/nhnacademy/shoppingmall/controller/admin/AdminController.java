package com.nhnacademy.shoppingmall.controller.admin;

import com.nhnacademy.shoppingmall.category.repository.impl.CategoryRepositoryImpl;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.common.util.PageUtil;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.repository.impl.ProductRepositoryImpl;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import com.nhnacademy.shoppingmall.product.service.impl.ProductServiceImpl;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import com.nhnacademy.shoppingmall.user.service.UserService;
import com.nhnacademy.shoppingmall.user.service.impl.UserServiceImpl;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Objects;

@RequestMapping(value = {"/admin/main.do"})
public class AdminController implements BaseController {
    private static final int USER_PAGE_SIZE = 3;

    private final ProductService productService = new ProductServiceImpl(
            new ProductRepositoryImpl(),
            new CategoryRepositoryImpl()
    );
    private UserService userService = new UserServiceImpl(new UserRepositoryImpl());

    // 사용자 권한 문제는 Admin filter에서 해결 됨
    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        List<Product> productList = productService.getAllProducts();
        int adminPage = 1;
        int userPage = 1;
        // admin 페이지 지정
        if (Objects.nonNull(req.getParameter("admin_page"))) {
            adminPage = Integer.parseInt(req.getParameter("admin_page"));
        }

        // 사용자 페이지 지정
        if (Objects.nonNull(req.getParameter("user_page"))) {
            userPage = Integer.parseInt(req.getParameter("user_page"));
        }
        Page<User> admins = userService.findAllByRole(adminPage, USER_PAGE_SIZE, User.Auth.ROLE_ADMIN);
        Page<User> users = userService.findAllByRole(userPage, USER_PAGE_SIZE, User.Auth.ROLE_USER);
        int adminPageCount = PageUtil.getPagesByTotalCount(admins.getTotalCount(), USER_PAGE_SIZE);
        int userPageCount = PageUtil.getPagesByTotalCount(users.getTotalCount(), USER_PAGE_SIZE);

        req.setAttribute("productList", productList);
        req.setAttribute("admins", admins.getContent());
        req.setAttribute("totalAdminPages", adminPageCount);
        req.setAttribute("adminPage", adminPage);
        req.setAttribute("users", users.getContent());
        req.setAttribute("totalUserPages", userPageCount);
        req.setAttribute("userPage", userPage);

        return "shop/admin/admin_product";
    }
}
