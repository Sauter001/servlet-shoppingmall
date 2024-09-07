package com.nhnacademy.shoppingmall.common.listener;

import com.nhnacademy.shoppingmall.category.domain.Category;
import com.nhnacademy.shoppingmall.category.exception.CategoryAlreadyExistsException;
import com.nhnacademy.shoppingmall.category.repository.impl.CategoryRepositoryImpl;
import com.nhnacademy.shoppingmall.category.service.CategoryService;
import com.nhnacademy.shoppingmall.category.service.impl.CategoryServiceImpl;
import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.product.repository.impl.ProductRepositoryImpl;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.exception.UserAlreadyExistsException;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import com.nhnacademy.shoppingmall.user.service.UserService;
import com.nhnacademy.shoppingmall.user.service.impl.UserServiceImpl;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.time.LocalDateTime;

@Slf4j
@WebListener
public class ApplicationListener implements ServletContextListener {
    private final UserService userService = new UserServiceImpl(new UserRepositoryImpl());
    private final CategoryService categoryService = new CategoryServiceImpl(
            new ProductRepositoryImpl(),
            new CategoryRepositoryImpl()
    );

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // application 시작시 테스트 계정인 admin,user 등록합니다. 만약 존재하면 등록하지 않습니다.
        DbConnectionThreadLocal.initialize();
        log.debug("application listener");
        User admin = new User("admin", "admin", "12345", "20020424", User.Auth.ROLE_ADMIN, 1000_000,
                              LocalDateTime.now(), null
        );
        User user = new User("user", "shrimp", "12345", "20020424", User.Auth.ROLE_USER, 1000_000,
                             LocalDateTime.now(), null
        );

        saveUser(admin);
        saveUser(user);

        // 초기 카테고리 등록
        Category category1 = new Category(0, "키보드");
        Category category2 = new Category(0, "마우스");
        Category category3 = new Category(0, "스피커");

        saveCategory(category1);
        saveCategory(category2);
        saveCategory(category3);

        DbConnectionThreadLocal.reset();
    }

    private void saveUser(User user) {
        try {
            userService.saveUser(user);
        } catch (UserAlreadyExistsException e) {
            log.debug("사용자 {} 이미 존재", user.getUserId());
        }
    }

    private void saveCategory(Category category) {
        try {
            categoryService.saveCategory(category);
        } catch (CategoryAlreadyExistsException e) {
            log.debug("카테고리 {} 이미 존재", category.getCategoryName());
        }
    }
}
