package com.nhnacademy.shoppingmall.controller.admin;

import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@RequestMapping(value = {"/admin/main.do"})
public class AdminController implements BaseController {

    // 사용자 권한 문제는 Admin filter에서 해결 됨
    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        return "shop/admin/admin_product";
    }
}
