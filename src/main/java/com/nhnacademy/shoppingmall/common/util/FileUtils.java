package com.nhnacademy.shoppingmall.common.util;

import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.Part;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class FileUtils {
    // todo: 이미지 저장 경로 지정
    public static final String DEFAULT_IMG_DIR = "D:/JavaProject/servlet-jsp-shoppingmall/src/main/resources/products";
    public static final String DEFAULT_THUMBNAIL_PREFIX = "/thumbnails/";
    public static final String DEFAULT_DETAIL_IMAGE_PREFIX = "/detail_img/";

    public FileUtils() {
        throw new IllegalStateException("Utility class");
    }

    public static boolean deleteThumbnailImg(String thumbnailImg) {
        String filePath = DEFAULT_IMG_DIR + DEFAULT_THUMBNAIL_PREFIX + thumbnailImg;
        File file = new File(filePath);

        return file.delete();
    }

    public static boolean deleteDetailImg(String detailImg) {
        String filePath = DEFAULT_IMG_DIR + DEFAULT_DETAIL_IMAGE_PREFIX + detailImg;
        File file = new File(filePath);

        return file.delete();
    }

    /* thumbnail, 상세 이미지에 따라 적절한 파일명 생성
     * 식별을 위해 multipart의  hashcode를 파일명에 덧붙임
     *  */
    public static String generateFileName(Map<String, String> fileInfo, Part part) {
        String imgType;
        String fileName = fileInfo.get("filename");
        if (fileInfo.get("name").equals("thumbnail")) {
            // 썸네일 이미지인 경우
            imgType = "thumbnail";
        } else {
            // 상세 이미지인 경우
            imgType = "detail";
        }

        return "product-" +
                imgType +
                "-" +
                part.hashCode() +
                "." +
                fileName.substring(fileName.lastIndexOf('.') + 1); // 확장자
    }

    public static String generateFileDir(Map<String, String> fileInfo) {
        String prefix;
        if (fileInfo.get("name").equals("thumbnail")) {
            prefix = DEFAULT_THUMBNAIL_PREFIX;
            // 썸네일 이미지인 경우
        } else {
            // 상세 이미지인 경우
            prefix = DEFAULT_DETAIL_IMAGE_PREFIX;
        }

        return DEFAULT_IMG_DIR + prefix + File.separator;
    }

    public static Map<String, String> extractFileInfo(String contentDisposition) {
        log.error("contentDisposition: {}", contentDisposition);
        Map<String, String> fileInfo = new HashMap<>();

        for (String token : contentDisposition.split(";")) {
            if (token.trim().contains("=")) {
                String trimmedToken = token.trim();
                int eqIndex = trimmedToken.indexOf('=');
                String key = trimmedToken.substring(0, eqIndex);
                String value = trimmedToken.substring(eqIndex + 2, trimmedToken.length() - 1);

                fileInfo.put(key, value);
            }
        }
        return fileInfo;
    }
}
