<%@ page contentType="text/html;charset=UTF-8" language="java" session="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<h1>장바구니</h1>
<hr/>
<div class="container-fluid">
    <c:set var="price" value="${0}"/>
    <%-- 상품 카드 생성 --%>
    <form method="post" action="/order.do">
        <c:forEach items="${sessionScope.cart.cartItemList}" var="item" varStatus="status">
            <c:set var="product" value="${item.product}"/>
            <input type="hidden" name="product_${status.index}" value="${product.productId}">
            <div class="card border-dark mb-3 mx-5">
                <div class="card-body">
                    <div class="row p-3" style="background-color: white">
                        <div class="col col-lg-2">
                            <img src="/images/products/thumbnails/${product.thumbnailImg}" class="w-100"/>
                        </div>
                        <div class="col col-lg-10">
                            <h4 class="mb-3">${product.name}</h4>
                            <input type="number" name="product_${product.productId}_quantity" value="${item.quantity}"
                                   class="fs-5 quantity-input"
                                   min="1"
                                   style="width: 100px" p-price="${product.price}" p-id="${product.productId}">
                            개
                            <a class="btn btn-danger ms-lg-3 ms-md-0 mt-lg-0"
                               href="/delete/cart.do?product_id=${product.productId}">🗑</a>
                        </div>
                    </div>
                </div>
                <div class="card-footer text-end fs-5">
                <span>
                    <c:set var="sumPrice" value="${product.price * item.quantity}"/>
                    <b id="sum-price-${product.productId}"><fmt:formatNumber value="${sumPrice}"/></b> 원
                    <input type="hidden" name="product_${product.productId}_price"
                           value="${sumPrice}">
                </span>
                </div>
            </div>
            <c:set var="price" value="${price + sumPrice}"/>
        </c:forEach>
        <div class="row mx-5 text-end">
            <label class="mb-3 fw-bold" for="address_id">배송 주소</label>
            <select class="form-select mb-3" name="address_id" id="address_id" required>
                <%-- 가장 최근에 추가된 주소를 기본으로 선택됨 --%>
                <c:forEach var="addr" items="${addressList}" varStatus="status">
                    <option ${status.index eq 0 ? 'selected' : ''} value="${addr.addressId}"
                                                                   class="text-end">${addr.address} -
                            ${addr.addressDetail}</option>
                </c:forEach>
            </select>
        </div>
        <div class="row mx-5">
            <div class="text-end">
                <span class="me-3">합계</span>
                <b class="fs-3 me-3">
                <span class="text-danger" id="totalPrice">
                    <fmt:formatNumber value="${price}"/>
                </span> 원
                </b>
                <input type="hidden" name="total_amount" value="${price}">
                <input type="submit" value="주문하기" class="btn btn-success btn-lg px-4">
            </div>
        </div>
    </form>
</div>
<script>
    // 상품 수마다 onchange event 추가
    document.querySelectorAll('.quantity-input').forEach(q => {
        q.addEventListener('change', function () {
            let quantity = parseInt(this.value);
            let price = parseInt(this.getAttribute('p-price'));
            let productId = this.getAttribute('p-id');

            // 합계 계산
            let sumPrice = quantity * price;

            // 상품 가격 합계 업데이트
            document.getElementById('sum-price-' + productId).innerHTML = sumPrice.toLocaleString();
            document.querySelector('input[name="product_' + productId + '_price"]').value = sumPrice;

            // 전체 합계 다시 계산
            updateTotalPrice();
        });
    });

    function updateTotalPrice() {
        let totalPrice = 0;
        document.querySelectorAll('.quantity-input').forEach(input => {
            let quantity = parseInt(input.value);
            let price = parseInt(input.getAttribute('p-price'));
            totalPrice += quantity * price;
            console.log(quantity, price)
        });

        // 전체 합계 업데이트
        document.getElementById('totalPrice').innerHTML = totalPrice.toLocaleString();
        document.querySelector('input[name="total_amount"]').value = totalPrice;
    }

    <c:if test="${param.is_failed eq 1}">
    alert("보유한 포인트가 부족합니다.");
    window.location.href = "/cart.do";
    </c:if>

    <c:if test="${empty addressList}">
    alert("주문 전 주소 등록이 필요합니다.");
    window.location.href = "/login.do";
    </c:if>
</script>


