<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<div class="container-fluid">
    <h1>Admin page</h1>
    <hr>
    <h2 class="m-3">상품 조회</h2>
    <div class="row">
        <div class="col col-lg-6">
            <a class="btn btn-success btn-lg" style="width: 100%" href="/admin/register.do">상품 추가</a>
        </div>
        <div class="col col-lg-6">
            <a class="btn btn-danger btn-lg" style="width: 100%">상품 삭제</a>
        </div>
    </div>
    <div class="row mt-4">
        <c:choose>
            <c:when test="${empty productList}">
                <div class="col-12 text-center">
                    <p class="fs-2">상품이 없습니다</p>
                </div>
            </c:when>
            <c:otherwise>
                <c:forEach var="product" items="${productList}" varStatus="status">
                    <div class="col-lg-4 col-md-6 mb-4">
                        <div class="card h-100">
                            <img class="card-img-top" src="images/${product.thumbnail}" alt="${product.name}">
                            <div class="card-body">
                                <h4 class="card-title">${product.name}</h4>
                                <h5>${product.price}원</h5>
                                <!-- 수정 버튼 추가 -->
                                <a href="/admin/edit.do?id=${product.product_id}" class="btn btn-primary">수정</a>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </div>
</div>
