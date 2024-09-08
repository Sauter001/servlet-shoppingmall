package com.nhnacademy.shoppingmall.controller.product;

import com.nhnacademy.shoppingmall.category.domain.Category;
import com.nhnacademy.shoppingmall.category.repository.impl.CategoryRepositoryImpl;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.repository.impl.ProductRepositoryImpl;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import com.nhnacademy.shoppingmall.product.service.impl.ProductServiceImpl;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

@RequestMapping(value = "/product.do")
public class ProductInfoController implements BaseController {
    public static final int DAY_2_SECONDS = 48 * 60 * 60;
    private final ProductService productService = new ProductServiceImpl(
            new ProductRepositoryImpl(),
            new CategoryRepositoryImpl()
    );

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        if (Objects.isNull(req.getParameter("id"))) {
            // 상품 id가 없으면 메인 화면으로 redirect
            return "redirect:/index.do";
        }

        int productId = Integer.parseInt(req.getParameter("id"));
        Product product = productService.getProduct(productId);
        String[] categoryNameList =
                productService.
                        getCategoriesOfProduct(productId)
                        .stream()
                        .map(Category::getCategoryName)
                        .collect(Collectors.toList())
                        .toArray(String[]::new);

        // 최근 본 상품 반영 위해 쿠키에 저장
        // 상품ID.상품ID. ... 구조
        String recentProducts = null;
        for (Cookie cookie : req.getCookies()) {
            if (cookie.getName().equals("recent")) {
                recentProducts = cookie.getValue();
            }
        }

        // 쿠키가 없는 경우 추가
        if (Objects.isNull(recentProducts)) {
            recentProducts = String.valueOf(productId);
        } else {
            // 그 외에는 중복이 아닌 경우 뒤에 추가
            if (!recentProducts.contains(Integer.toString(productId))) {
                recentProducts += "." + productId;
            }

            // 상품 수가 5개 넘으면 가장 앞의 것을 제거
            String[] recentProductsArray = recentProducts.split("\\.");
            if (recentProductsArray.length > 5) {
                String[] result = Arrays.copyOfRange(recentProductsArray, 1,
                                                     recentProductsArray.length
                );
                recentProducts = String.join(".", result);
            }
        }

        Cookie cookie = new Cookie("recent", recentProducts);
        cookie.setMaxAge(DAY_2_SECONDS); // 본 시점에서 2일 동안 유효
        resp.addCookie(cookie);

        req.setAttribute("product", product);
        req.setAttribute("categoryList", categoryNameList);
        return "/shop/product/product_info";
    }
}
