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


@RequestMapping(value = "/update/address.do")
public class AddressUpdateController implements BaseController {
    private final AddressService addressService = new AddressServiceImpl(
            new AddressRepositoryImpl(),
            new UserRepositoryImpl()
    );

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        String userId = req.getParameter("user_id");
        String sessionUserId = (String) req.getSession(false).getAttribute("user_id");
        int addressId = Integer.parseInt(req.getParameter("address_id"));

        // 로그인 아이디와 수정할 주소와 연결된 아이디가 불일치 -> 메인 화면 redirect
        if (!sessionUserId.equals(userId)) {
            return "redirect:/index.do";
        }

        Address address = addressService.getAddress(addressId);
        req.setAttribute("address", address);
        return "/mypage/address/address_update";
    }
}
