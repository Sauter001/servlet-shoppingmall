package com.nhnacademy.shoppingmall.controller.mypage;

import com.nhnacademy.shoppingmall.address.domain.Address;
import com.nhnacademy.shoppingmall.address.repository.impl.AddressRepositoryImpl;
import com.nhnacademy.shoppingmall.address.service.AddressService;
import com.nhnacademy.shoppingmall.address.service.impl.AddressServiceImpl;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import com.nhnacademy.shoppingmall.user.service.UserService;
import com.nhnacademy.shoppingmall.user.service.impl.UserServiceImpl;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

@RequestMapping(value = "/mypage/profile.do")
public class MyPageController implements BaseController {
    private final UserService userService = new UserServiceImpl(new UserRepositoryImpl());
    private final AddressService addressService = new AddressServiceImpl(
            new AddressRepositoryImpl(),
            new UserRepositoryImpl()
    );

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        String id = req.getParameter("id");

        // parameter가 없으면 main 화면으로 이동
        if (Objects.isNull(id)) {
            return "redirect:/index.do";
        }

        User user = userService.getUser(id);
        String formattedLatestLoginAt = user.getLatestLoginAt().format(
                DateTimeFormatter.ofPattern("yyyy년 MM월 dd일 HH시 mm분 ss초")
        );
        List<Address> addressList = addressService.getAddressesByUserId(user.getUserId());
        req.setAttribute("user", user);
        req.setAttribute("latestLoginAt", formattedLatestLoginAt);
        req.setAttribute("addressList", addressList);

        return "/mypage/profile";
    }
}
