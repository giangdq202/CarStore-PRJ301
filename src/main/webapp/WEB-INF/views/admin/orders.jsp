<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="../layouts/header.jsp">
    <jsp:param name="title" value="Manage Orders - Car Store"/>
</jsp:include>

<div class="max-w-6xl mx-auto">
    <h1 class="text-3xl font-bold mb-6">
        <i class="fas fa-shopping-cart text-blue-600"></i> Manage Orders
    </h1>
    
    <!-- Filter -->
    <form action="${pageContext.request.contextPath}/admin/orders" method="get" class="mb-6">
        <div class="flex gap-2">
            <select name="status" class="px-4 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500">
                <option value="">All Status</option>
                <option value="PENDING" ${status == 'PENDING' ? 'selected' : ''}>Pending</option>
                <option value="CONFIRMED" ${status == 'CONFIRMED' ? 'selected' : ''}>Confirmed</option>
                <option value="SHIPPING" ${status == 'SHIPPING' ? 'selected' : ''}>Shipping</option>
                <option value="COMPLETED" ${status == 'COMPLETED' ? 'selected' : ''}>Completed</option>
                <option value="CANCELLED" ${status == 'CANCELLED' ? 'selected' : ''}>Cancelled</option>
            </select>
            <button type="submit" class="bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700">
                Filter
            </button>
        </div>
    </form>
    
    <!-- Orders Table -->
    <div class="bg-white rounded-lg shadow-md overflow-hidden">
        <c:choose>
            <c:when test="${empty orders}">
                <p class="p-6 text-gray-500 text-center">No orders found</p>
            </c:when>
            <c:otherwise>
                <table class="w-full">
                    <thead class="bg-gray-100">
                        <tr>
                            <th class="px-4 py-3 text-left">Order ID</th>
                            <th class="px-4 py-3 text-left">Customer</th>
                            <th class="px-4 py-3 text-center">Items</th>
                            <th class="px-4 py-3 text-center">Total</th>
                            <th class="px-4 py-3 text-center">Status</th>
                            <th class="px-4 py-3 text-center">Date</th>
                            <th class="px-4 py-3 text-center">Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${orders}" var="order">
                            <tr class="border-t hover:bg-gray-50">
                                <td class="px-4 py-3 font-semibold">#${order.id}</td>
                                <td class="px-4 py-3">${order.customerName}</td>
                                <td class="px-4 py-3 text-center">${order.items.size()}</td>
                                <td class="px-4 py-3 text-center font-semibold">
                                    <fmt:formatNumber value="${order.totalAmount}" type="currency" currencySymbol="$"/>
                                </td>
                                <td class="px-4 py-3 text-center">
                                    <c:choose>
                                        <c:when test="${order.status == 'PENDING'}">
                                            <span class="px-2 py-1 bg-yellow-100 text-yellow-800 rounded text-sm">Pending</span>
                                        </c:when>
                                        <c:when test="${order.status == 'CONFIRMED'}">
                                            <span class="px-2 py-1 bg-blue-100 text-blue-800 rounded text-sm">Confirmed</span>
                                        </c:when>
                                        <c:when test="${order.status == 'SHIPPING'}">
                                            <span class="px-2 py-1 bg-purple-100 text-purple-800 rounded text-sm">Shipping</span>
                                        </c:when>
                                        <c:when test="${order.status == 'COMPLETED'}">
                                            <span class="px-2 py-1 bg-green-100 text-green-800 rounded text-sm">Completed</span>
                                        </c:when>
                                        <c:when test="${order.status == 'CANCELLED'}">
                                            <span class="px-2 py-1 bg-red-100 text-red-800 rounded text-sm">Cancelled</span>
                                        </c:when>
                                    </c:choose>
                                </td>
                                <td class="px-4 py-3 text-center text-gray-500 text-sm">
                                    <fmt:formatDate value="${order.createdAtDate}" pattern="MMM dd, yyyy"/>
                                </td>
                                <td class="px-4 py-3 text-center">
                                    <div class="flex justify-center gap-2">
                                        <a href="${pageContext.request.contextPath}/admin/orders/detail?id=${order.id}" 
                                           class="text-blue-600 hover:text-blue-800" title="View Details">
                                            <i class="fas fa-eye"></i>
                                        </a>
                                        <c:if test="${order.status != 'COMPLETED' and order.status != 'CANCELLED'}">
                                            <form action="${pageContext.request.contextPath}/admin/orders/update-status" method="post" class="inline">
                                                <input type="hidden" name="id" value="${order.id}">
                                                <select name="status" onchange="this.form.submit()" 
                                                        class="text-sm border rounded px-2 py-1">
                                                    <option value="">Update...</option>
                                                    <c:if test="${order.status == 'PENDING'}">
                                                        <option value="CONFIRMED">Confirm</option>
                                                    </c:if>
                                                    <c:if test="${order.status == 'CONFIRMED'}">
                                                        <option value="SHIPPING">Ship</option>
                                                    </c:if>
                                                    <c:if test="${order.status == 'SHIPPING'}">
                                                        <option value="COMPLETED">Complete</option>
                                                    </c:if>
                                                    <option value="CANCELLED">Cancel</option>
                                                </select>
                                            </form>
                                        </c:if>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </div>
    
    <div class="mt-4">
        <a href="${pageContext.request.contextPath}/admin" class="text-blue-600 hover:underline">
            <i class="fas fa-arrow-left mr-2"></i> Back to Dashboard
        </a>
    </div>
</div>

<jsp:include page="../layouts/footer.jsp"/>
