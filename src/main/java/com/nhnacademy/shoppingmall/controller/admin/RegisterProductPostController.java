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

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Map;

@Slf4j
@RequestMapping(method = RequestMapping.Method.POST, value = {"/admin/register.do"})
public class RegisterProductPostController implements BaseController {
    private static final String CONTENT_DISPOSITION = "Content-Disposition";
    private static final String NOT_SELECTED = "none";

    private final ProductService productService = new ProductServiceImpl(
            new ProductRepositoryImpl(),
            new CategoryRepositoryImpl()
    );

    private static void createDirectoryIfNotExist(String filePath) {
        File dir = new File(filePath).getParentFile();

        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        // Content-Disposition 헤더 구조
        // Content-Disposition: form-data;name="thumbnail";filename="bluetooth-keyboarrd.jpg"

        try {
            String thumbnailImg = null;
            String detailImg = "";

            for (Part part : req.getParts()) {
                String contentDisposition = part.getHeader(CONTENT_DISPOSITION);
                if (contentDisposition.contains("filename=")) {
                    Map<String, String> fileInfo = FileUtils.extractFileInfo(contentDisposition);

                    if (part.getSize() > 0) {
                        // 상품 아이디 적용 후 file에 저장
                        // 파일 형식 product-(thumbnail | detail)-(hashcode).(확장자)
                        String fileDir = FileUtils.generateFileDir(fileInfo);
                        String fileName = FileUtils.generateFileName(fileInfo, part);
                        if (fileInfo.get("name").equals("thumbnail")) {
                            thumbnailImg = fileName;
                        } else {
                            detailImg = fileName;
                        }

                        createDirectoryIfNotExist(fileDir + fileName);
                        part.write(fileDir + fileName);
                        part.delete();
                    }
                }
            }

            // 상품 레코드 생성
            Product product = new Product(
                    0,
                    Integer.parseInt(req.getParameter("price")),
                    req.getParameter("product-name"),
                    req.getParameter("desc"),
                    thumbnailImg,
                    detailImg
            );
            productService.saveProduct(product);

            String[] categories = new String[]{
                    req.getParameter("category_1"),
                    req.getParameter("category_2"),
                    req.getParameter("category_3")
            };
            int[] selectedCategories =
                    Arrays.stream(categories)
                            .filter(c -> !c.equals(NOT_SELECTED))
                            .mapToInt(Integer::parseInt)
                            .distinct()
                            .toArray();

            // 중복으로 선택된 카테고리는 통합
            // 카테고리 등록
            for (int categoryId : selectedCategories) {
                productService.putProductInCategory(product.getProductId(), categoryId);
            }
        } catch (IOException | ServletException e) {
            throw new RuntimeException(e);
        }

        return "redirect:/admin/main.do";
    }
}
