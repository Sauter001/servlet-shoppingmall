package com.nhnacademy.shoppingmall.mytest.address.repository.impl;

import com.nhnacademy.shoppingmall.address.domain.Address;
import com.nhnacademy.shoppingmall.address.repository.AddressRepository;
import com.nhnacademy.shoppingmall.address.repository.impl.AddressRepositoryImpl;
import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
public class AddressRepositoryTest {
    UserRepository userRepository = new UserRepositoryImpl();
    AddressRepository addressRepository = new AddressRepositoryImpl();
    User testUser;
    Address address1, address2;

    @BeforeEach
    void init() {
        DbConnectionThreadLocal.initialize();
        testUser = new User("user1", "username", "12345", "20020424", User.Auth.ROLE_USER, 1000000,
                            LocalDateTime.now(), null
        );
        address1 = new Address(0, "user1", "대전광역시 유성구", null);
        address2 = new Address(0, "user1", "서울특별시 마포구", null);

        userRepository.save(testUser);
        addressRepository.save(address1);
        addressRepository.save(address2);
    }

    @AfterEach
    void tearDown() {
        DbConnectionThreadLocal.setSqlError(true);
        DbConnectionThreadLocal.reset();
    }

    @Test
    @DisplayName("주소 id로 주소들 찾기")
    void findAddressesByAddressId() {
        Optional<Address> addressOptional = addressRepository.findAddressByAddressId(address1.getAddressId());

        Assertions.assertEquals(address1, addressOptional.get());
    }

    @Test
    @DisplayName("사용자 id로 주소들 찾기")
    void findAddressesByUserId() {
        String userId = testUser.getUserId();
        List<Address> addresses = addressRepository.findAddressesByUserId(userId);

        Assertions.assertEquals(addresses.size(), 2);
    }

    // 중복 주소 추가 가능하다고 가정
    @Test
    @DisplayName("주소 추가")
    void save() {
        String userId = testUser.getUserId();
        Address address = new Address(0, userId, "addr", null);
        int res = addressRepository.save(address);

        Assertions.assertAll(
                () -> Assertions.assertEquals(1, res),
                () -> Assertions.assertEquals(
                        1,
                        addressRepository.countByAddressId(address.getAddressId())
                ),
                () -> Assertions.assertEquals(
                        address,
                        addressRepository.findAddressByAddressId(address.getAddressId()).get()
                )
        );
    }

    @Test
    @DisplayName("주소 수정")
    void update() {
        address1.setAddressDetail("XXX 아파트 111호");
        int res = addressRepository.update(address1);

        Assertions.assertAll(
                () -> Assertions.assertEquals(1, res),
                () -> Assertions.assertNotNull(addressRepository.findAddressByAddressId(address1.getAddressId()))
        );
    }

    @Test
    @DisplayName("주소 삭제")
    void deleteByAddressId() {
        int result = addressRepository.deleteByAddressId(address1.getAddressId());
        Assertions.assertAll(
                () -> Assertions.assertEquals(1, result),
                () -> Assertions.assertFalse(addressRepository.findAddressByAddressId(address1.getAddressId()).isPresent())
        );
    }
}
