package com.nhnacademy.shoppingmall.controller.admin;

import com.nhnacademy.shoppingmall.category.domain.Category;
import com.nhnacademy.shoppingmall.category.repository.impl.CategoryRepositoryImpl;
import com.nhnacademy.shoppingmall.category.service.CategoryService;
import com.nhnacademy.shoppingmall.category.service.impl.CategoryServiceImpl;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.repository.impl.ProductRepositoryImpl;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import com.nhnacademy.shoppingmall.product.service.impl.ProductServiceImpl;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

@Slf4j
@RequestMapping(value = "/admin/edit.do")
public class EditProductController implements BaseController {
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
        try {
            int productId = Integer.parseInt(req.getParameter("id"));
            Product product = productService.getProduct(productId);
            List<Category> categoryList = categoryService.getAllCategories();
            List<Category> productCategoryList = productService.getCategoriesOfProduct(productId);
            req.setAttribute("product", product);
            req.setAttribute("categoryList", categoryList);
            req.setAttribute("productCategoryList", productCategoryList);

            return "/shop/admin/register_product";
        } catch (NumberFormatException e) {
            // 상품 번호 외의 parameter -> register로 리다이렉트
            return "redirect:/admin/register.do";
        }
    }
}
