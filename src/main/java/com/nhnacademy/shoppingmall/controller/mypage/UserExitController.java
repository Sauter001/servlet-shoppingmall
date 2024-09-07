package com.nhnacademy.shoppingmall.controller.mypage;

import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import com.nhnacademy.shoppingmall.user.service.UserService;
import com.nhnacademy.shoppingmall.user.service.impl.UserServiceImpl;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.Objects;

@RequestMapping(method = RequestMapping.Method.POST, value = "/mypage/delete.do")
public class UserExitController implements BaseController {
    private static final UserService userService = new UserServiceImpl(new UserRepositoryImpl());

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        // 탈퇴 시 메인 화면으로 이동
        String userId = req.getParameter("user_id");
        userService.deleteUser(userId);

        // session 해제
        HttpSession session = req.getSession(false);
        if (Objects.nonNull(session.getAttribute("user_id"))) {
            session.invalidate();
        }

        return "redirect:/";
    }
}
