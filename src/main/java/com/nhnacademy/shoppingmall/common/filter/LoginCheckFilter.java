package com.nhnacademy.shoppingmall.common.filter;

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
@WebFilter(filterName = "LoginCheckFilter", urlPatterns = "/mypage/*")
public class LoginCheckFilter extends HttpFilter {
    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws IOException,
            ServletException {
        // /mypage/ 하위경로의 접근은 로그인한 사용자만 접근할 수 있습니다.
        log.debug("Login checking...");
        HttpSession session = req.getSession(false); // session이 없으면 null

        if (Objects.nonNull(session.getAttribute("user_id"))) {
            // 로그인 상태 -> 요청을 계속 처리
            chain.doFilter(req, res);
        } else {
            res.sendRedirect("/login.do");
        }
    }
}