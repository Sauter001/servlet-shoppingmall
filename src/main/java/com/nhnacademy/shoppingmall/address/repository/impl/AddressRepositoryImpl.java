package com.nhnacademy.shoppingmall.address.repository.impl;

import com.nhnacademy.shoppingmall.address.domain.Address;
import com.nhnacademy.shoppingmall.address.repository.AddressRepository;
import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AddressRepositoryImpl implements AddressRepository {
    @Override
    public Optional<Address> findAddressByAddressId(int addressId) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT * FROM addresses WHERE address_id = ?"
        )) {
            preparedStatement.setInt(1, addressId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    Address address = new Address(
                            resultSet.getInt(1),
                            resultSet.getString(2),
                            resultSet.getString(3),
                            resultSet.getString(4)
                    );
                    return Optional.of(address);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    @Override
    public List<Address> findAddressesByUserId(String userId) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT a.address_id, a.user_id, a.address, a.address_detail " +
                        "FROM addresses a JOIN users u ON a.user_id = u.user_id " +
                        "WHERE u.user_id = ?"
        )) {
            preparedStatement.setString(1, userId);
            List<Address> addresses = new ArrayList<>();

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    Address address = new Address(
                            resultSet.getInt(1),
                            resultSet.getString(2),
                            resultSet.getString(3),
                            resultSet.getString(4)
                    );
                    addresses.add(address);
                }
            }

            return addresses;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int save(Address address) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO addresses(user_id, address, address_detail) VALUES (?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
        )) {
            preparedStatement.setString(1, address.getUserId());
            preparedStatement.setString(2, address.getAddress());
            preparedStatement.setString(3, address.getAddressDetail());

            int rows = preparedStatement.executeUpdate();
            if (rows == 0) {
                throw new SQLException("주소 생성 실패. 0개 행 반환");
            }

            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generateId = generatedKeys.getInt(1);
                    address.setAddressId(generateId);
                } else {
                    throw new SQLException("주소 생성 실패. ID 가져오지 못함");
                }
            }

            return rows;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int update(Address address) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE addresses " +
                        "SET address = ?, address_detail = ? " +
                        "WHERE address_id = ?"
        )) {
            preparedStatement.setString(1, address.getAddress());
            preparedStatement.setString(2, address.getAddressDetail());
            preparedStatement.setInt(3, address.getAddressId());
            return preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int deleteByAddressId(int addressId) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM addresses WHERE address_id = ?"
        )) {
            preparedStatement.setInt(1, addressId);
            return preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int countByAddressId(int addressId) {
        int count = 0;
        Connection connection = DbConnectionThreadLocal.getConnection();
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT COUNT(*) cnt FROM addresses WHERE address_id = ?"
        )) {
            preparedStatement.setInt(1, addressId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    count = resultSet.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return count;
    }
}
