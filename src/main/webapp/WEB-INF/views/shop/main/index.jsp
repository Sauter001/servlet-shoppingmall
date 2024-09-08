<%--
  Created by IntelliJ IDEA.
  User: nhn
  Date: 2023/11/08
  Time: 10:20 AM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<h1 class="my-4 text-center">NHN Academy Shoppingmall 🛒</h1>
<div class="container-fluid">
    <h2>최근 본 상품</h2>
    <hr/>
    <div class="row mb-3">
        <c:forEach var="p" items="${recent}">
            <div class="col-lg-2">
                <a href="/product.do?id=${p.productId}" style="text-decoration: none; color: black">
                    <div class="card shadow-sm">
                        <img class="card-img-top"
                             src="${empty p.thumbnailImg ? '/resources/no-image.png' :
                                     '/images/products/thumbnails/' += p.thumbnailImg}"
                             alt="${p.name}">
                        <div class="card-body">
                            <h4 class="card-title">${p.name}</h4>
                            <h5 class="text-right"><b><fmt:formatNumber value="${p.price}"/> 원</b></h5>
                        </div>
                    </div>
                </a>
            </div>
        </c:forEach>
    </div>
</div>
<div class="container-fluid">
    <div class="row mb-3">
        <div class="col">
            <a class="btn btn-outline-dark" href="/index.do"
               style="width: 100%">전체</a>
        </div>
        <c:forEach var="c" items="${categoryList}">
            <div class="col">
                <a class="btn btn-outline-dark" href="/index.do?c=${c.categoryId}"
                   style="width: 100%">${c.categoryName}</a>
            </div>
        </c:forEach>
    </div>
</div>
<div class="row row-cols-1 row-cols-sm-2 row-cols-md-3 g-3">
    <c:choose>
        <c:when test="${empty productList}">
            <div class="col-12 mt-5 text-center">
                <p class="fs-2">상품이 없습니다</p>
            </div>
        </c:when>
        <c:otherwise>
            <%--
                    Tomcat server.xml에
                    <Context docBase="[이미지 저장 경로]" path="/images" reloadable="true"/>
                    지정 후 재배포 필요
            --%>
            <c:forEach var="product" items="${productList}" varStatus="status">
                <div class="col-lg-3 col-md-6 mb-4">
                    <a href="/product.do?id=${product.productId}" style="text-decoration: none; color: black">
                        <div class="card shadow-sm">
                            <img class="card-img-top"
                                 src="${empty product.thumbnailImg ? '/resources/no-image.png' :
                                     '/images/products/thumbnails/' += product.thumbnailImg}"
                                 alt="${product.name}">
                            <div class="card-body">
                                <h4 class="card-title">${product.name}</h4>
                                <h5 class="text-right"><b><fmt:formatNumber value="${product.price}"/> 원</b></h5>
                            </div>
                        </div>
                    </a>
                </div>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</div>
<div class="row">
    <nav>
        <ul class="pagination d-flex justify-content-center">
            <c:forEach var="p" begin="1" end="${totalPages}">
                <li class="page-item ${p eq param.page ? 'active' : ''}">
                    <a class="page-link"
                       href="/index.do?page=${p}${empty param.c ? '' : '&c=' += param.c}${empty param.q ? '' : '&q='
                       += param.q}">
                            ${p}
                    </a>
                </li>
            </c:forEach>
        </ul>
    </nav>
</div>