package com.nhnacademy.shoppingmall.controller.error;

import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Slf4j
@RequestMapping(method = RequestMapping.Method.POST, value = {"/error.do"})
public class ErrorPostController implements BaseController {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        log.debug("Code: {}", req.getAttribute("status_code"));
        log.debug("Code: {}", req.getAttribute(RequestDispatcher.ERROR_STATUS_CODE));

        return "/error/error";
    }
}
