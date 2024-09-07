<%--
  Created by IntelliJ IDEA.
  User: ASUS
  Date: 24. 9. 6.
  Time: 오후 6:11
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="container-fluid">
    <h1>주소 수정</h1>
    <hr/>
    <form method="post" action="/update/address.do">
        <input type="hidden" name="address_id" value="${address.addressId}">
        <div class="form-floating mb-3">
            <input type="text" class="form-control fs-5" placeholder="address" name="address" id="address"
                   value="${address.address}"/>
            <label for="address">주소</label>
        </div>
        <div class="form-floating mb-3">
            <input type="text" class="form-control fs-5" placeholder="address detail" name="address_detail"
                   id="address_detail"
                   value="${address.addressDetail}"/>
            <label for="address_detail">상세 주소</label>
        </div>
        <input type="submit" class="btn btn-primary" value="수정">
    </form>
</div>
