<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="../layouts/header.jsp">
    <jsp:param name="title" value="My Orders - Car Store"/>
</jsp:include>

<div class="max-w-4xl mx-auto">
    <h1 class="text-3xl font-bold mb-6">
        <i class="fas fa-receipt text-blue-600"></i> My Orders
    </h1>
    
    <c:choose>
        <c:when test="${empty orders}">
            <div class="bg-white rounded-lg shadow-md p-8 text-center">
                <i class="fas fa-receipt text-6xl text-gray-300 mb-4"></i>
                <p class="text-gray-500 text-xl mb-4">You haven't placed any orders yet</p>
                <a href="${pageContext.request.contextPath}/" 
                   class="inline-block bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700">
                    Start Shopping
                </a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="space-y-4">
                <c:forEach items="${orders}" var="order">
                    <div class="bg-white rounded-lg shadow-md overflow-hidden">
                        <div class="bg-gray-50 px-6 py-4 flex justify-between items-center">
                            <div>
                                <span class="font-bold">Order #${order.id}</span>
                                <span class="text-gray-500 ml-4">
                                    <fmt:formatDate value="${order.createdAtDate}" pattern="MMM dd, yyyy HH:mm"/>
                                </span>
                            </div>
                            <div class="flex items-center gap-4">
                                <c:choose>
                                    <c:when test="${order.status == 'PENDING'}">
                                        <span class="px-3 py-1 bg-yellow-100 text-yellow-800 rounded-full text-sm">Pending</span>
                                    </c:when>
                                    <c:when test="${order.status == 'CONFIRMED'}">
                                        <span class="px-3 py-1 bg-blue-100 text-blue-800 rounded-full text-sm">Confirmed</span>
                                    </c:when>
                                    <c:when test="${order.status == 'SHIPPING'}">
                                        <span class="px-3 py-1 bg-purple-100 text-purple-800 rounded-full text-sm">Shipping</span>
                                    </c:when>
                                    <c:when test="${order.status == 'COMPLETED'}">
                                        <span class="px-3 py-1 bg-green-100 text-green-800 rounded-full text-sm">Completed</span>
                                    </c:when>
                                    <c:when test="${order.status == 'CANCELLED'}">
                                        <span class="px-3 py-1 bg-red-100 text-red-800 rounded-full text-sm">Cancelled</span>
                                    </c:when>
                                </c:choose>
                                <a href="${pageContext.request.contextPath}/orders/detail?id=${order.id}" 
                                   class="text-blue-600 hover:underline">
                                    View Details <i class="fas fa-arrow-right ml-1"></i>
                                </a>
                            </div>
                        </div>
                        <div class="px-6 py-4">
                            <div class="flex justify-between items-center">
                                <div>
                                    <span class="text-gray-500">${order.items.size()} item(s)</span>
                                </div>
                                <div class="text-xl font-bold text-blue-600">
                                    <fmt:formatNumber value="${order.totalAmount}" type="currency" currencySymbol="$"/>
                                </div>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<jsp:include page="../layouts/footer.jsp"/>
