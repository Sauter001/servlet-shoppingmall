package com.nhnacademy.shoppingmall.address.service.impl;

import com.nhnacademy.shoppingmall.address.domain.Address;
import com.nhnacademy.shoppingmall.address.exception.AddressNotFoundException;
import com.nhnacademy.shoppingmall.address.repository.AddressRepository;
import com.nhnacademy.shoppingmall.address.service.AddressService;
import com.nhnacademy.shoppingmall.user.exception.UserNotFoundException;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;

import java.util.List;
import java.util.Optional;

public class AddressServiceImpl implements AddressService {
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressServiceImpl(AddressRepository addressRepository, UserRepository userRepository) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Address getAddress(int addressId) {
        Optional<Address> addressOptional = addressRepository.findAddressByAddressId(addressId);

        return addressOptional.orElse(null);
    }

    @Override
    public List<Address> getAddressesByUserId(String userId) {
        if (userRepository.countByUserId(userId) == 0) {
            throw new UserNotFoundException(userId);
        }

        return addressRepository.findAddressesByUserId(userId);
    }

    @Override
    public void saveAddress(Address address, String userId) {
        // address 자체는 중복 저장 가능하다고 가정 (PK auto increment)
        if (userRepository.countByUserId(userId) == 0) {
            throw new UserNotFoundException(userId);
        }

        address.setUserId(userId);
        addressRepository.save(address);
    }

    @Override
    public void updateAddress(Address address) {
        if (addressRepository.countByAddressId(address.getAddressId()) == 0) {
            throw new AddressNotFoundException(address.getAddressId());
        }

        addressRepository.update(address);
    }

    @Override
    public void delete(int addressId) {
        if (addressRepository.countByAddressId(addressId) == 0) {
            throw new AddressNotFoundException(addressId);
        }

        addressRepository.deleteByAddressId(addressId);
    }
}
