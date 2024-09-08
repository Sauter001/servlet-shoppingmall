<%@ page contentType="text/html;charset=UTF-8" language="java" session="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<%-- 실제 계정과 로그인 사용자 ID와 프로필 id가 다르면 메인 화면으로 redirect --%>
<c:if test="${sessionScope.user_id != user.userId}">
    <script>
        alert("잘못된 접근입니다.");
        window.location.href = "/index.do"
    </script>
</c:if>

<div class="container-fluid">
    <div class="row">
        <div class="col-lg-2 col-md-4">
            <img src="/resources/default-profile.png" alt="default profile" style="width: 100%"/>
        </div>
        <div class="col-lg-10 col-md-8">
            <div class="row mb-3">
                <div class="col-lg-2 fs-3"><b>이름</b></div>
                <div class="col-lg-4 fs-3">${user.userName}
                    <c:if test="${user.userAuth eq 'ROLE_ADMIN'}">
                        <span class="badge rounded-pill bg-success">관리자</span>
                    </c:if>
                </div>
                <div class="col-lg-2 fs-3"><b>생일</b></div>
                <div class="col-lg-4 fs-3">${user.userBirth}</div>
            </div>
            <div class="row mb-3">
                <div class="col-lg-2 fs-3"><b>잔여 포인트</b></div>
                <div class="col-lg-8 fs-3"><fmt:formatNumber value="${user.userPoint}"/> 점</div>
            </div>

            <div class="row mb-3">
                <div class="col-lg-2 fs-5"><b>최근 로그인: </b></div>
                <div class="col-lg-auto fs-5">
                    ${latestLoginAt}
                </div>
            </div>
        </div>
        <div class="row mb-3">
            <div class="col-lg-6 mt-3">
                <h2>주소</h2>
                <hr/>
                <div class="row mb-3">
                    <form method="post" action="/add/address.do" id="address-form">
                        <h4>주소 추가</h4>
                        <div class="form-floating mb-3">
                            <input type="text" class="form-control" name="address" id="i-address" placeholder="주소">
                            <label for="i-address">주소</label>
                        </div>
                        <div class="form-floating mb-3">
                            <input type="text" class="form-control" name="address_detail" id="i-address-detail"
                                   placeholder="상세 주소">
                            <label for="i-address-detail">상세 주소</label>
                        </div>
                        <input class="form-control btn-primary" type="submit" value="주소 등록">
                    </form>
                </div>
                <div class="row mb-3 overflow-auto" style="height: 400px">
                    <%-- 주소 리스트 --%>
                    <c:choose>
                        <c:when test="${empty addressList}">
                            <div class="text-center fs-4">
                                주소가 없습니다
                            </div>
                        </c:when>
                        <c:otherwise>
                            <c:forEach items="${addressList}" var="addr" varStatus="status">
                                <div class="col-12">
                                    <div class="card mb-3">
                                        <div class="card-header">
                                            주소 ${status.index + 1}
                                        </div>
                                        <div class="card-body">
                                            <div class="d-flex justify-content-between align-items-center">
                                                <div>
                                                    <h5 class="card-title">${addr.address}</h5>
                                                    <p class="card-text">${addr.addressDetail}</p>
                                                </div>
                                                <div>
                                                    <a href="/update/address.do?address_id=${addr.addressId}&user_id=${sessionScope.user_id}"
                                                       class="btn btn-success mx-2 p-3 fs-5">📝</a>
                                                    <form class="d-inline-block" method="post"
                                                          action="/delete/address.do">
                                                        <input type="hidden" name="address_id"
                                                               value="${addr.addressId}"/>
                                                        <input type="submit" class="btn btn-danger p-3 fs-5"
                                                               value="🗑️"/>
                                                    </form>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>

                </div>
            </div>
            <%-- 주문 정보 --%>
            <div class="col-lg-6 mt-3">
                <h2>주문 정보</h2>
                <hr/>
            </div>

            <div class="col-lg-6 mt-3">
                <h2>포인트 적립 내역</h2>
                <hr/>
                <div class="row mb-3">
                    <c:forEach items="${pointHistoryList}" var="p">
                        <div class="col-lg-6 col-md-12">
                            <div class="card mb-3">
                                <div class="card-header">
                                    <b>${p.description}</b>
                                </div>
                                <div class="card-body">
                                    <span
                                            class="${p.amount > 0 ? 'text-success' : 'text-danger'}">
                                            ${p.amount > 0 ? '+' : ''}${p.amount}</span>
                                </div>
                                <div class="card-footer">
                                    <fmt:parseDate
                                            value="${p.recordDate}" pattern="yyyy-MM-dd'T'HH:mm" var="parsedDateTime"
                                            type="both"/>
                                    <fmt:formatDate pattern="yyyy년 MM월 dd일 HH:mm:ss" value="${parsedDateTime}"/>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </div>
                <div class="row mb-3">
                    <nav>
                        <ul class="pagination d-flex justify-content-center">
                            <c:forEach var="p" begin="1" end="${totalPointPages}">
                                <li class="page-item ${p eq param.point_page ? 'active' : ''}">
                                    <c:url var="pointUrl" value="/mypage/profile.do" scope="request">
                                        <c:param name="id" value="${user.userId}"/>
                                        <c:param name="point_page" value="${p}"/>
                                    </c:url>
                                    <a class="page-link"
                                       href="${pointUrl}">
                                            ${p}
                                    </a>
                                </li>
                            </c:forEach>
                        </ul>
                    </nav>
                </div>
            </div>
        </div>
        <hr/>
        <div class="row">
            <div class="col">
                <form id="delete-form" method="post" action="/mypage/delete.do">
                    <input type="hidden" name="user_id" value="${user.userId}">
                    <button class="btn btn-danger">탈퇴</button>
                </form>
            </div>
        </div>
    </div>
</div>
<script>
    function deleteUser(e) {
        let result = confirm("정말 탈퇴하시겠습니까?");
        e.preventDefault();
        if (result) {
            alert("탈퇴되었습니다.");
            const form = document.getElementById("delete-form");
            form.submit();
        }
    }

    document.getElementById("delete-form").addEventListener("click", (e) => {
        deleteUser(e);
    });
</script>
