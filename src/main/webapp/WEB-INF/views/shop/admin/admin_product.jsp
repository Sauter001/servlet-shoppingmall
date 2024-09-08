<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<div class="container-fluid">
    <h1>Admin page</h1>
    <hr>
    <h2 class="m-3">회원 정보</h2>
    <div class="row">
        <div class="col-lg-6 col-md-12">
            <h3>사용자</h3>
            <c:forEach var="user" items="${users}">
                <div class="card mb-2">
                    <div class="card-header">${user.userId}</div>
                    <div class="card-body">
                        <h4>${user.userName}</h4>
                        <fmt:parseDate
                                value="${user.createdAt}" pattern="yyyy-MM-dd'T'HH:mm" var="parsedDateTime"
                                type="both"/>
                        <p>가입일: <fmt:formatDate pattern="yyyy년 MM월 dd일 HH:mm:ss" value="${parsedDateTime}"/></p>
                    </div>
                </div>
            </c:forEach>
            <!-- pagination -->
            <nav>
                <ul class="pagination">
                    <c:forEach var="p" begin="1" end="${totalUserPages}">
                        <li class="page-item ${p eq param.user_page ? 'active' : ''}">
                            <a class="page-link"
                               href="/admin/main.do?admin_page=${adminPage}&user_page=${p}">
                                    ${p}
                            </a>
                        </li>
                    </c:forEach>
                </ul>
            </nav>
        </div>
        <div class="col-lg-6 col-md-12">
            <h3>관리자</h3>
            <c:forEach var="admin" items="${admins}">
                <div class="card mb-2">
                    <div class="card-header">${admin.userId}</div>
                    <div class="card-body">
                        <h4>${admin.userName}</h4>
                        <fmt:parseDate
                                value="${admin.createdAt}" pattern="yyyy-MM-dd'T'HH:mm" var="parsedDateTime"
                                type="both"/>
                        <p>가입일: <fmt:formatDate pattern="yyyy년 MM월 dd일 HH:mm:ss" value="${parsedDateTime}"/></p>
                    </div>
                </div>
            </c:forEach>
            <nav>
                <ul class="pagination">
                    <c:forEach var="p" begin="1" end="${totalAdminPages}">
                        <li class="page-item ${p eq param.admin_page ? 'active' : ''}">
                            <a class="page-link"
                               href="/admin/main.do?admin_page=${p}&user_page=${userPage}">
                                    ${p}
                            </a>
                        </li>
                    </c:forEach>
                </ul>
            </nav>
        </div>
    </div>

    <hr/>
    <h2 class="m-3">상품 조회</h2>
    <div class="row">
        <div class="col col-lg-6">
            <a class="btn btn-success btn-lg" style="width: 100%" href="/admin/register.do">상품 추가</a>
        </div>
        <div class="col col-lg-6">
            <a class="btn btn-danger btn-lg" style="width: 100%" onclick="submitProductsToDelete()">상품 삭제</a>
        </div>
    </div>
    <form id="product-form" action="/admin/delete.do" method="post">
        <div class="row mt-4">
            <c:choose>
                <c:when test="${empty productList}">
                    <div class="col-12 text-center">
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
                            <div class="card h-100">
                                <img class="card-img-top"
                                     src="${empty product.thumbnailImg ? '/resources/no-image.png' :
                                     '/images/products/thumbnails/' += product.thumbnailImg}"
                                     alt="${product.name}">
                                <div class="card-body">
                                    <h4 class="card-title">${product.name}</h4>
                                    <h5 class="text-right"><b>${product.price}원</b></h5>
                                    <!-- 수정 버튼 추가 -->
                                    <a href="/admin/edit.do?id=${product.productId}"
                                       class="btn btn-primary">수정</a>
                                    <input class="ms-4" type="checkbox" name="to_delete"
                                           id="to_delete_${product.productId}" value="${product.productId}">
                                    <label for="to_delete_${product.productId}">삭제</label>
                                </div>
                            </div>
                        </div>
                    </c:forEach>

                </c:otherwise>
            </c:choose>
        </div>
    </form>
</div>

<script>
    const submitProductsToDelete = () => {
        const form = document.getElementById("product-form");
        const checkedBoxes = document.querySelectorAll('input[name="to_delete"]:checked');

        if (checkedBoxes.length === 0) {
            alert("하나 이상의 옵션을 선택하세요.");
            return; // 체크박스가 선택되지 않았다면, 함수 종료
        }

        form.submit();
    };
</script>