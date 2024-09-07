<%--
  Created by IntelliJ IDEA.
  User: ASUS
  Date: 24. 9. 4.
  Time: 오전 11:17
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<div class="container-fluid">
    <c:set var="isRegister" value="${empty requestScope.product}"/>
    <h1 class="mb-3">${isRegister ? "상품 등록" : "상품 수정"}</h1>
    <form method="post" action="${isRegister ? '/admin/register.do' : '/admin/edit.do'}" enctype="multipart/form-data">
        <%-- 업데이트 시 product id도 함께 전달 --%>
        <c:if test="${not isRegister}">
            <input type="hidden" name="product-id" value="${product.productId}">
        </c:if>
        <div class="mb-3">
            <div class="input-group">
                <span class="input-group-text" id="p-currency">가격(원)</span>
                <input type="number" class="form-control" placeholder="1000" name="price" id="i-price"
                       value="${product.price}"
                       required>
                <span class="input-group-text" id="p-name">상품명</span>
                <input type="text" class="form-control" placeholder="무선 블루투스 마우스" name="product-name" id="i-name"
                       value="${product.name}"
                       required>
            </div>
        </div>
        <div class="mb-3">
            <div class="input-group">
                <span class="input-group-text">상품 설명</span>
                <textarea class="form-control" rows="10" aria-label="상품 설명" name="desc"
                          id="i-desc">${product.description}</textarea>
            </div>
        </div>
        <div class="mb-3">
            <div class="input-group">
                <span class="input-group-text">카테고리</span>
                <%-- 카테고리 3개 선택 --%>
                <c:forEach var="i" begin="1" end="3">
                    <c:set var="selectedCategory"
                           value="${not empty productCategoryList ? productCategoryList[i - 1] : ''}"/>
                    <select class="form-select" name="category_${i}">
                        <option ${isRegister ? 'selected' : ''} value="none">(없음)</option>
                        <c:forEach items="${categoryList}" var="category">
                            <option value="${category.categoryId}" ${not empty selectedCategory && selectedCategory.categoryId ==
                                    category.categoryId ?
                                    'selected' : ''}>${category.categoryName}</option>
                        </c:forEach>
                    </select>
                </c:forEach>
            </div>
        </div>
        <div class="mb-3 row">
            <div class="col col-lg-6">
                <label class="input-group-text" for="thumbnail"><b>썸네일</b></label>
                <input type="file" class="form-control ml-2" id="thumbnail" name="thumbnail">
            </div>
            <div class="col col-lg-6">
                <label class="input-group-text" for="detail-img"><b>상세 이미지</b></label>
                <input type="file" class="form-control" id="detail-img"
                       name="detail-img" ${isRegister ? 'required' : ''}>
            </div>
        </div>
        <div class="input-group mb-3">
            <input type="submit" class="btn btn-primary p-4" value="${isRegister ? '등록' : '수정'}" style="width: 100%">
        </div>
    </form>
</div>
