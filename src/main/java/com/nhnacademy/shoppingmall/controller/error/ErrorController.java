package com.nhnacademy.shoppingmall.controller.error;

import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Slf4j
@RequestMapping(method = RequestMapping.Method.GET, value = {"/error.do"})
public class ErrorController implements BaseController {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        log.debug("Error controller 진입");
        return "/error/error";
    }
}
