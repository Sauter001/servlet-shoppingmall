package com.nhnacademy.shoppingmall.product.repository.impl;

import com.nhnacademy.shoppingmall.category.domain.Category;
import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;
import com.nhnacademy.shoppingmall.user.domain.User;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
public class ProductRepositoryImpl implements ProductRepository {
    @Override
    public Optional<Product> findByProductId(int productId) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT * FROM products WHERE product_id = ?"
        )) {
            preparedStatement.setInt(1, productId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    Product product = new Product(
                            resultSet.getInt(1),
                            resultSet.getInt(2),
                            resultSet.getString(3),
                            resultSet.getString(4),
                            Objects.nonNull(resultSet.getString(5)) ? resultSet.getString(5) : null,
                            resultSet.getString(6)
                    );
                    return Optional.of(product);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    @Override
    public List<Product> findAllProducts() {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM products")) {
            List<Product> products = new ArrayList<>();
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    Product product = new Product(
                            resultSet.getInt(1),
                            resultSet.getInt(2),
                            resultSet.getString(3),
                            resultSet.getString(4),
                            Objects.nonNull(resultSet.getString(5)) ? resultSet.getString(5) : null,
                            resultSet.getString(6)
                    );
                    products.add(product);
                }
            }

            return products;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Category> findCategoriesOfProduct(int productId) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT c.category_id, c.category_name FROM " +
                        "category c JOIN product_category pc ON c.category_id = pc.category_id " +
                        "WHERE  pc.product_id = ?"
        )) {
            List<Category> categories = new ArrayList<>();
            preparedStatement.setInt(1, productId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    Category category = new Category(
                            resultSet.getInt(1),
                            resultSet.getString(2)
                    );
                    categories.add(category);
                }
            }

            return categories;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int save(Product product) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO products(price, name, description, thumbnail_img, detail_img) VALUES (?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
        )) {
            preparedStatement.setInt(1, product.getPrice());
            preparedStatement.setString(2, product.getName());
            preparedStatement.setString(3, Objects.nonNull(product.getDescription()) ? product.getDescription() : null);
            preparedStatement.setString(4, product.getThumbnailImg());
            preparedStatement.setString(5, product.getDetailImg());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating product failed, no rows affected.");
            }

            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    product.setProductId(generatedId);
                } else {
                    throw new SQLException("Creating product failed, no ID obtained.");
                }
            }
            return affectedRows;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int putProductInCategory(int productId, int categoryId) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO product_category VALUES (?, ?)"
        )) {
            preparedStatement.setInt(1, productId);
            preparedStatement.setInt(2, categoryId);

            return preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int deleteProductInCategory(int productId, int categoryId) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM product_category WHERE product_id = ? AND category_id = ?"
        )) {
            preparedStatement.setInt(1, productId);
            preparedStatement.setInt(2, categoryId);

            return preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int deleteByProductId(int productId) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM products WHERE product_id = ?"
        )) {
            preparedStatement.setInt(1, productId);
            return preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int update(Product product) {
        Connection connection = DbConnectionThreadLocal.getConnection();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE products " +
                        "SET price = ?, name = ?, description = ?, thumbnail_img = ?, detail_img = ? " +
                        "WHERE product_id = ?"
        )) {
            preparedStatement.setInt(1, product.getPrice());
            preparedStatement.setString(2, product.getName());
            preparedStatement.setString(3, product.getDescription());
            preparedStatement.setString(4, product.getThumbnailImg());
            preparedStatement.setString(5, product.getDetailImg());
            preparedStatement.setInt(6, product.getProductId());
            return preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int countByProductId(int productId) {
        int count = 0;
        // userId와 일치하는 회원의 count를 반환합니다.
        Connection connection = DbConnectionThreadLocal.getConnection();
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT COUNT(*) cnt FROM products WHERE product_id = ?"
        )) {
            preparedStatement.setInt(1, productId);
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

    @Override
    public int countByProductName(String productName) {
        int count = 0;
        // userId와 일치하는 회원의 count를 반환합니다.
        Connection connection = DbConnectionThreadLocal.getConnection();
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT COUNT(*) cnt FROM products WHERE name = ?"
        )) {
            preparedStatement.setString(1, productName);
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

    @Override
    public long totalCount() {
        Connection connection = DbConnectionThreadLocal.getConnection();
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT COUNT(*) FROM products"
        )) {
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return 0L;
    }

    @Override
    public long totalCountByCategory(int categoryId) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT COUNT(*) FROM products p JOIN product_category pc ON p.product_id = pc.product_id " +
                        "WHERE pc.category_id = ?"
        )) {
            preparedStatement.setInt(1, categoryId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return 0L;
    }

    @Override
    public Page<Product> findAll(int page, int pageSize) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        long totalCount = totalCount();

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT * FROM products " +
                        "ORDER BY name " +
                        "LIMIT ?, ?"
        )) {
            preparedStatement.setInt(1, (page - 1) * pageSize);
            preparedStatement.setInt(2, pageSize);

            List<Product> products = new ArrayList<>();
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    Product product = new Product(
                            resultSet.getInt(1),
                            resultSet.getInt(2),
                            resultSet.getString(3),
                            resultSet.getString(4),
                            resultSet.getString(5),
                            resultSet.getString(6)
                    );
                    products.add(product);
                }
            }
            return new Page<>(products, totalCount);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Page<Product> findAllByCategoryId(int page, int pageSize, int categoryId) {
        Connection connection = DbConnectionThreadLocal.getConnection();
        long totalCount = totalCountByCategory(categoryId);

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT * FROM products p JOIN product_category pc ON " +
                        "p.product_id = pc.product_id " +
                        "WHERE pc.category_id = ? " +
                        "ORDER BY p.name " +
                        "LIMIT ?, ?"
        )) {
            preparedStatement.setInt(1, categoryId);
            preparedStatement.setInt(2, (page - 1) * pageSize);
            preparedStatement.setInt(3, pageSize);

            List<Product> products = new ArrayList<>();
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    Product product = new Product(
                            resultSet.getInt(1),
                            resultSet.getInt(2),
                            resultSet.getString(3),
                            resultSet.getString(4),
                            resultSet.getString(5),
                            resultSet.getString(6)
                    );
                    products.add(product);
                }
            }
            return new Page<>(products, totalCount);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
