package com.nhnacademy.shoppingmall.controller.admin;

import com.nhnacademy.shoppingmall.category.repository.impl.CategoryRepositoryImpl;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.common.util.FileUtils;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.repository.impl.ProductRepositoryImpl;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import com.nhnacademy.shoppingmall.product.service.impl.ProductServiceImpl;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

@Slf4j
@RequestMapping(method = RequestMapping.Method.POST, value = {"/admin/delete.do"})
public class DeleteProductController implements BaseController {
    private final ProductService productService = new ProductServiceImpl(
            new ProductRepositoryImpl(),
            new CategoryRepositoryImpl()
    );

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        log.debug("checked: {}", Arrays.toString(req.getParameterValues("to_delete")));
        int[] productIdsToDelete =
                Arrays.stream(req.getParameterValues("to_delete")).mapToInt(Integer::parseInt).toArray();

        for (int productId : productIdsToDelete) {
            // 상품 이미지 정보 가져오기
            Product product = productService.getProduct(productId);
            String thumbnailImg = product.getThumbnailImg();
            String detailImg = product.getDetailImg();

            // 이미지 삭제
            FileUtils.deleteThumbnailImg(thumbnailImg);
            FileUtils.deleteDetailImg(detailImg);

            // 상품 정보 삭제
            productService.deleteProduct(productId);
        }

        return "redirect:/admin/main.do";
    }
}
