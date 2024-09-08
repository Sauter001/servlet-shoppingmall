package com.nhnacademy.shoppingmall.controller.product;

import com.nhnacademy.shoppingmall.category.domain.Category;
import com.nhnacademy.shoppingmall.category.repository.impl.CategoryRepositoryImpl;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.repository.impl.ProductRepositoryImpl;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import com.nhnacademy.shoppingmall.product.service.impl.ProductServiceImpl;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Objects;
import java.util.stream.Collectors;

@RequestMapping(value = "/product.do")
public class ProductInfoController implements BaseController {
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

        req.setAttribute("product", product);
        req.setAttribute("categoryList", categoryNameList);
        return "/shop/product/product_info";
    }
}
