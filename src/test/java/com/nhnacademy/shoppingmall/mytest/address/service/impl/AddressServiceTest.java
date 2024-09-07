package com.nhnacademy.shoppingmall.mytest.address.service.impl;

import com.nhnacademy.shoppingmall.address.domain.Address;
import com.nhnacademy.shoppingmall.address.repository.AddressRepository;
import com.nhnacademy.shoppingmall.address.service.AddressService;
import com.nhnacademy.shoppingmall.address.service.impl.AddressServiceImpl;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.exception.UserNotFoundException;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;

@Slf4j
@ExtendWith(MockitoExtension.class)
public class AddressServiceTest {
    private final AddressRepository addressRepository = Mockito.mock(AddressRepository.class);
    private final UserRepository userRepository = Mockito.mock(UserRepository.class);
    private final AddressService addressService = new AddressServiceImpl(addressRepository, userRepository);

    private Address testAddress;
    private User testUser;

    @BeforeEach
    void setUp() {
        // 테스트 데이터 초기화
        testAddress = new Address(0, "user1", "대전시", "아파트 602호");
        testUser = new User("user1", "김나무", "password", "20020424", User.Auth.ROLE_USER, 0, LocalDateTime.now(), null);
    }

    @Test
    @DisplayName("사용자의 주소 추가")
    void saveAddressToUser() {
        Mockito.when(userRepository.countByUserId(anyString())).thenReturn(1);
        Mockito.when(addressRepository.save(any(Address.class))).thenReturn(1);

        // when
        addressService.saveAddress(testAddress, testUser.getUserId());

        // then
        Mockito.verify(userRepository, Mockito.times(1)).countByUserId(anyString());
        Mockito.verify(addressRepository, Mockito.times(1)).save(Mockito.any(Address.class));
    }

    @Test
    @DisplayName("없는 사용자의 주소 추가")
    void saveAddressToUser_userNotFound() {
        Mockito.when(userRepository.countByUserId(anyString())).thenReturn(0);
        Mockito.when(addressRepository.save(any(Address.class))).thenReturn(1);

        Assertions.assertThrows(UserNotFoundException.class, () -> {
            addressService.saveAddress(testAddress, testUser.getUserId());
        });
    }

    @Test
    @DisplayName("사용자 주소 조회")
    void getAddressByUserId() {
        Mockito.when(addressRepository.findAddressesByUserId(testUser.getUserId())).thenReturn(List.of(testAddress));

        // when
        List<Address> result = addressService.getAddressesByUserId(testUser.getUserId());

        // then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals(testAddress.getAddress(), result.get(0).getAddress());
        Mockito.verify(addressRepository, Mockito.times(1)).findAddressesByUserId(testUser.getUserId());
    }

    @Test
    @DisplayName("존재하지 않는 사용자로 주소 조회 시 오류 발생")
    void getAddressByNonExistentUser() {
        // given
        Mockito.when(userRepository.countByUserId(anyString())).thenReturn(0);

        // when & then
        Assertions.assertThrows(UserNotFoundException.class, () -> {
            addressService.getAddressesByUserId(testUser.getUserId());
        });
        Mockito.verify(userRepository, Mockito.times(1)).countByUserId(testUser.getUserId());
    }

    @Test
    @DisplayName("주소 삭제")
    void deleteAddress() {
        // given
        Mockito.when(addressRepository.countByAddressId(anyInt())).thenReturn(1);
        Mockito.when(addressRepository.deleteByAddressId(testAddress.getAddressId())).thenReturn(1);

        // when
        addressService.delete(testAddress.getAddressId());

        // then
        Mockito.verify(addressRepository, Mockito.times(1)).countByAddressId(anyInt());
        Mockito.verify(addressRepository, Mockito.times(1)).deleteByAddressId(anyInt());
    }
}
