package com.nhnacademy.shoppingmall.controller.address;

import com.nhnacademy.shoppingmall.address.domain.Address;
import com.nhnacademy.shoppingmall.address.repository.impl.AddressRepositoryImpl;
import com.nhnacademy.shoppingmall.address.service.AddressService;
import com.nhnacademy.shoppingmall.address.service.impl.AddressServiceImpl;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Objects;

@RequestMapping(method = RequestMapping.Method.POST, value = "/add/address.do")
public class AddressAddController implements BaseController {
    private final AddressService addressService = new AddressServiceImpl(
            new AddressRepositoryImpl(),
            new UserRepositoryImpl()
    );

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        String userId = (String) req.getSession(false).getAttribute("user_id");
        String addressMain = req.getParameter("address");
        String addressDetail = req.getParameter("address_detail");

        // 로그인 상태가 아닐 때 시도인 경우 메인 화면 리다이렉트
        if (Objects.isNull(userId)) {
            return "redirect:/index.do";
        }

        Address address = new Address(0, userId, addressMain, addressDetail);
        addressService.saveAddress(address, userId);

        return "redirect:/mypage/profile.do?id=" + userId;
    }
}
