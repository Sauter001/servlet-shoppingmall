package com.nhnacademy.shoppingmall.common.filter;

import lombok.extern.slf4j.Slf4j;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.annotation.WebInitParam;
import java.io.IOException;

@Slf4j
@WebFilter(filterName = "CharacterEncodingFilter", initParams = {@WebInitParam(name = "encoding", value = "UTF-8")},
        urlPatterns = {"/*"})
public class CharacterEncodingFilter implements Filter {
    private String encoding;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        encoding = filterConfig.getInitParameter("encoding");
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        // UTF-8 인코딩, initParams의 encoding parameter value값을 charset 으로 지정합니다.
        // @WebFilter(initParams = {@WebInitParam(name = "encoding",value = "UTF-8")}
        log.debug("Encoding: {}", encoding);
        servletRequest.setCharacterEncoding(encoding);
        servletResponse.setCharacterEncoding(encoding);
        filterChain.doFilter(servletRequest, servletResponse);
    }

}
