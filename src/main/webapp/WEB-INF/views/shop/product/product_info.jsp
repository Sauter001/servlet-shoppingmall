<%--
  Created by IntelliJ IDEA.
  User: ASUS
  Date: 24. 9. 5.
  Time: 오후 9:29
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<div class="container-fluid">
    <div class="row mb-3">
        <div class="col-lg-4 col-md-12">
            <img src="/images/products/thumbnails/${product.thumbnailImg}" style="width: 100%"/>
        </div>
        <div class="col-lg-8">
            <h2><b>${product.name}</b></h2>
            <hr class="mb-4"/>
            <h3 class="text-danger mb-5"><b><fmt:formatNumber value="${product.price}"/> 원</b></h3>
            <p class="fs-5 mb-3">
                카테고리: ${fn:join(categoryList, ', ')}
            </p>
            <p class="fs-5 mb-4">${product.description}</p>
            <form method="post" action="/add/cart.do">
                <input type="hidden" name="product_id" id="product_id" value="${product.productId}"/>
                <div class="d-flex flex-row align-item-center">
                    <div class="mx-2">
                        <label for="i-quantity" class="mb-1">수량</label>
                        <input type="number" class="form-control" value="1" min="1" name="quantity" id="i-quantity">
                    </div>
                    <div class="mx-2 flex-grow-1">
                        <input type="submit" class="btn btn-lg btn-success p-3" style="width: 100%"
                               value="장바구니에 담기"/>
                    </div>
                </div>
            </form>
        </div>
    </div>
    <div class="row mb-3">
        <hr/>
        <div class="accordion" id="product-accordion">
            <div class="accordion-item">
                <h2 class="accordion-header">
                    <button class="accordion-button collapsed" type="button" data-bs-toggle="collapse"
                            data-bs-target="#collapse-product" aria-expanded="false" aria-controls="collapse-product">
                        상세 정보 보기
                    </button>
                </h2>
                <div id="collapse-product" class="accordion-collapse collapse" data-bs-parent="#product-accordion">
                    <div class="accordion-body">
                        <div class="col-lg-12">
                            <img class="mx-auto d-block" src="/images/products/detail_img/${product.detailImg}"
                                 style="width: 80%"/>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
<script>
    <c:if test="${param.is_exist eq '1'}">
    alert("해당 상품을 장바구니에 이미 담았습니다.");
    window.location.href = "/product.do?id=" + ${product.productId};
    </c:if>
</script>