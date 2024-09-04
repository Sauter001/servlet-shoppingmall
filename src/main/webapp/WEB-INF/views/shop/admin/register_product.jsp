<%--
  Created by IntelliJ IDEA.
  User: ASUS
  Date: 24. 9. 4.
  Time: 오전 11:17
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="container-fluid">
    <h1 class="mb-3">상품 등록</h1>
    <form method="post" action="/admin/register.do" enctype="multipart/form-data">
        <div class="mb-3">
            <div class="input-group">
                <span class="input-group-text" id="p-currency">가격(원)</span>
                <input type="number" class="form-control" placeholder="1000" name="price" id="i-price" required>
                <span class="input-group-text" id="p-name">상품명</span>
                <input type="text" class="form-control" placeholder="무선 블루투스 마우스" name="product-name" id="i-name"
                       required>
            </div>
        </div>
        <div class="mb-3">
            <div class="input-group">
                <span class="input-group-text">상품 설명</span>
                <textarea class="form-control" rows="10" aria-label="상품 설명" name="desc" id="i-desc"></textarea>
            </div>
        </div>
        <div class="mb-3 row">
            <div class="col col-lg-6">
                <label class="input-group-text" for="thumbnail"><b>썸네일</b></label>
                <input type="file" class="form-control ml-2" id="thumbnail" name="thumbnail">
            </div>
            <div class="col col-lg-6">
                <label class="input-group-text" for="detail-img"><b>상세 이미지</b></label>
                <input type="file" class="form-control" id="detail-img" name="detail-img" required>
            </div>
        </div>
        <div class="input-group mb-3">
            <input type="submit" class="btn btn-primary p-4" value="등록" style="width: 100%">
        </div>
    </form>
</div>
