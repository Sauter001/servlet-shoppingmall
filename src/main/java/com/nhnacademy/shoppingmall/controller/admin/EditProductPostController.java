package com.nhnacademy.shoppingmall.controller.admin;

import com.nhnacademy.shoppingmall.category.domain.Category;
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
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@RequestMapping(method = RequestMapping.Method.POST, value = {"/admin/edit.do"})
public class EditProductPostController implements BaseController {
    public static final String DEFAULT_IMG_DIR = "D:/JavaProject/servlet-jsp-shoppingmall/src/main/resources/products";
    public static final String DEFAULT_THUMBNAIL_PREFIX = "/thumbnails/";
    public static final String DEFAULT_DETAIL_IMAGE_PREFIX = "/detail_img/";
    public static final String NO_IMAGE_PATH = "/resources/no-image.png";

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

    private static void deleteImgIfExist(String imgFile, String fileDir) {
        if (Objects.nonNull(imgFile) && !imgFile.isEmpty()) {
            // 기존 썸네일이나 상세 이미지가 존재하는 경우는 삭제
            File fileToDelete = new File(fileDir + imgFile);
            fileToDelete.delete();
        }
    }

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        // Content-Disposition 헤더 구조
        // Content-Disposition: form-data;name="thumbnail";filename="bluetooth-keyboarrd.jpg"
        int oldProductId = Integer.parseInt(req.getParameter("product-id"));
        Product oldProduct = productService.getProduct(oldProductId);

        try {
            String thumbnailImg = oldProduct.getThumbnailImg();
            String detailImg = oldProduct.getDetailImg();

            for (Part part : req.getParts()) {
                // 파일이 없는 경우는 넘어감
                if (part == null || part.getSize() == 0) {
                    continue;
                }

                String contentDisposition = part.getHeader(CONTENT_DISPOSITION);
                if (contentDisposition.contains("filename=")) {
                    Map<String, String> fileInfo = FileUtils.extractFileInfo(contentDisposition);

                    if (part.getSize() > 0) {
                        // 상품 아이디 적용 후 file에 저장
                        // 파일 형식 product-(thumbnail | detail)-(hashcode).(확장자)
                        String fileDir = FileUtils.generateFileDir(fileInfo);
                        String fileName = FileUtils.generateFileName(fileInfo, part);
                        if (fileInfo.get("name").equals("thumbnail")) {
                            deleteImgIfExist(thumbnailImg, fileDir);
                            thumbnailImg = fileName;
                        } else {
                            deleteImgIfExist(detailImg, fileDir);
                            detailImg = fileName;
                        }

                        createDirectoryIfNotExist(fileDir + fileName);
                        part.write(fileDir + fileName);
                        part.delete();
                    }
                }
            }

            // 상품 레코드 업데이트
            Product product = new Product(
                    oldProductId,
                    Integer.parseInt(req.getParameter("price")),
                    req.getParameter("product-name"),
                    req.getParameter("desc"),
                    thumbnailImg,
                    detailImg
            );
            productService.updateProduct(product);

            List<String> categories = List.of(
                    req.getParameter("category_1"),
                    req.getParameter("category_2"),
                    req.getParameter("category_3")
            );

            List<Integer> beforeCategoryIds =
                    productService
                            .getCategoriesOfProduct(product.getProductId())
                            .stream().map(Category::getCategoryId)
                            .collect(Collectors.toList());
            List<Integer> selectedCategoryIds =
                    categories.stream()
                            .filter(c -> !c.equals(NOT_SELECTED))
                            .mapToInt(Integer::parseInt)
                            .distinct().boxed().collect(Collectors.toList());

            // 이전 카테고리 정보 삭제
            for (int c : beforeCategoryIds) {
                productService.deleteProductInCategory(product.getProductId(), c);
            }

            // 중복으로 선택된 카테고리는 통합
            // 카테고리 등록
            for (int categoryId : selectedCategoryIds) {
                productService.putProductInCategory(product.getProductId(), categoryId);
            }
        } catch (IOException | ServletException e) {
            throw new RuntimeException(e);
        }

        return "redirect:/admin/main.do";
    }
}
