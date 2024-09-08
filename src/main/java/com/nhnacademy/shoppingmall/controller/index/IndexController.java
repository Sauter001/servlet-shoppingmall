package com.nhnacademy.shoppingmall.controller.index;

import com.nhnacademy.shoppingmall.category.domain.Category;
import com.nhnacademy.shoppingmall.category.repository.impl.CategoryRepositoryImpl;
import com.nhnacademy.shoppingmall.category.service.CategoryService;
import com.nhnacademy.shoppingmall.category.service.impl.CategoryServiceImpl;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.common.util.PageUtil;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.repository.impl.ProductRepositoryImpl;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import com.nhnacademy.shoppingmall.product.service.impl.ProductServiceImpl;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@RequestMapping(method = RequestMapping.Method.GET, value = {"/index.do"})
public class IndexController implements BaseController {
    private final ProductService productService = new ProductServiceImpl(
            new ProductRepositoryImpl(),
            new CategoryRepositoryImpl()
    );
    private final CategoryService categoryService = new CategoryServiceImpl(
            new ProductRepositoryImpl(),
            new CategoryRepositoryImpl()
    );

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        int page = 1;
        Page<Product> productPage = null;

        if (Objects.nonNull(req.getParameter("page"))) {
            page = Integer.parseInt(req.getParameter("page"));
        }

        // 검색 query가 있는 경우는 카테고리 무시
        if (Objects.nonNull(req.getParameter("c")) && Objects.isNull(req.getParameter("q"))) {
            int categoryId = Integer.parseInt(req.getParameter("c"));
            productPage = productService.findAllByCategoryId(page, PageUtil.PAGE_SIZE, categoryId);
        } else {
            productPage = productService.findAll(page, PageUtil.PAGE_SIZE);
        }

        int totalPages = PageUtil.getPagesByTotalCount(productPage.getTotalCount());

        List<Product> productList = productPage.getContent();
        // 검색 query에 대해 키워드 filtering 수행
        if (Objects.nonNull(req.getParameter("q"))) {
            String keyword = req.getParameter("q");
            productList =
                    productPage.getContent().stream().filter(p -> p.getName().contains(keyword)).collect(Collectors.toList());
        }

        // 최근 상품 표시를 위해 쿠키 정보 가져오기
        // 상품ID.상품ID. ... 구조
        String recentProducts = null;
        for (Cookie cookie : req.getCookies()) {
            if (cookie.getName().equals("recent")) {
                recentProducts = cookie.getValue();
            }
        }

        List<Product> recentProductList = new ArrayList<>();
        if (Objects.nonNull(recentProducts)) {
            int[] recentProductIdArr = Arrays.stream(recentProducts.split("\\.")).mapToInt(Integer::parseInt).toArray();
            for (int p : recentProductIdArr) {
                recentProductList.add(productService.getProduct(p));
            }
        }

        List<Category> categoryList = categoryService.getAllCategories();
        log.debug("category list: {}", categoryList.toString());
        req.setAttribute("productList", productList);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("categoryList", categoryList);
        req.setAttribute("recent", recentProductList);

        return "shop/main/index";
    }
}