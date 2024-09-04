package com.nhnacademy.shoppingmall.controller.auth;

import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.exception.UserNotFoundException;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import com.nhnacademy.shoppingmall.user.service.UserService;
import com.nhnacademy.shoppingmall.user.service.impl.UserServiceImpl;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@RequestMapping(method = RequestMapping.Method.POST, value = "/loginAction.do")
public class LoginPostController implements BaseController {

    private final UserService userService = new UserServiceImpl(new UserRepositoryImpl());

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        // 로그인 구현, session은 60분동안 유지됩니다.
        HttpSession session = req.getSession(true);
        String userId = req.getParameter("user_id");
        String userPassword = req.getParameter("user_password");

        try {
            User user = userService.doLogin(userId, userPassword);

            session.setMaxInactiveInterval(60 * 60); // 로그인된 session은 60분간 유지
            session.setAttribute("user_id", user.getUserId());
            session.setAttribute("user_role", user.getUserAuth()); // 사용자 role 설정}

            return "redirect:/index.do";
        } catch (UserNotFoundException e) {
            session.invalidate();
            return "redirect:/login.do";
        }
    }
}
