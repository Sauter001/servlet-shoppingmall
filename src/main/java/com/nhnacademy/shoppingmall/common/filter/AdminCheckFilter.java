package com.nhnacademy.shoppingmall.common.filter;

import com.nhnacademy.shoppingmall.user.domain.User;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Objects;

@Slf4j
@WebFilter(filterName = "AdminCheckFilter", urlPatterns = "/admin/*")
public class AdminCheckFilter extends HttpFilter {
    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws IOException, ServletException {
        // /admin/ 하위 요청은 관리자 권한의 사용자만 접근할 수 있습니다. ROLE_USER가 접근하면 403 Forbidden 에러처리
        HttpSession session = req.getSession(false); // session이 없으면 null

        if (Objects.isNull(session)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Permission denied");
            return;
        }

        // 로그인 시 user_id, user_role 지정 필요
        User.Auth auth = (User.Auth) session.getAttribute("user_role");

        if (Objects.isNull(auth) || auth.equals(User.Auth.ROLE_USER)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Permission denied");
            return;
        }

        chain.doFilter(req, res);
    }
}

