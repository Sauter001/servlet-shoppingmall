package com.nhnacademy.shoppingmall.controller.auth;

import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.controller.exception.BirthFormatException;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import com.nhnacademy.shoppingmall.user.service.UserService;
import com.nhnacademy.shoppingmall.user.service.impl.UserServiceImpl;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;

@Slf4j
@RequestMapping(method = RequestMapping.Method.POST, value = "/signup.do")
public class RegisterPostController implements BaseController {
    private final UserService userService = new UserServiceImpl(new UserRepositoryImpl());

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        // 회원가입 성공 시 로그인 화면으로 이동
        String usedId = req.getParameter("user_id");
        String userName = req.getParameter("user_name");
        String userPassword = req.getParameter("user_password");
        String userBirth = req.getParameter("user_birth").replace("-", "");

        if (userBirth.length() != 8) {
            try {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "생일 입력 형식이 맞지 않습니다.");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            throw new BirthFormatException(userBirth);
        }

        User user = new User(
                usedId,
                userName,
                userPassword,
                userBirth,
                User.Auth.ROLE_USER,
                1000_000,
                LocalDateTime.now(),
                null
        );
        userService.saveUser(user);
        return "redirect:/login.do";
    }
}
