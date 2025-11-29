<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="../layouts/header.jsp">
    <jsp:param name="title" value="Admin Dashboard - Car Store"/>
</jsp:include>

<div class="max-w-6xl mx-auto">
    <h1 class="text-3xl font-bold mb-6">
        <i class="fas fa-tachometer-alt text-blue-600"></i> Admin Dashboard
    </h1>
    
    <!-- Stats Cards -->
    <div class="grid grid-cols-1 md:grid-cols-4 gap-6 mb-8">
        <div class="bg-white rounded-lg shadow-md p-6">
            <div class="flex items-center">
                <div class="p-3 bg-blue-100 rounded-full mr-4">
                    <i class="fas fa-car text-blue-600 text-xl"></i>
                </div>
                <div>
                    <p class="text-gray-500 text-sm">Products</p>
                    <p class="text-2xl font-bold">${stats.productCount}</p>
                </div>
            </div>
        </div>
        
        <div class="bg-white rounded-lg shadow-md p-6">
            <div class="flex items-center">
                <div class="p-3 bg-green-100 rounded-full mr-4">
                    <i class="fas fa-shopping-cart text-green-600 text-xl"></i>
                </div>
                <div>
                    <p class="text-gray-500 text-sm">Orders</p>
                    <p class="text-2xl font-bold">${stats.orderCount}</p>
                </div>
            </div>
        </div>
        
        <c:if test="${sessionScope.user.role == 'ADMIN'}">
            <div class="bg-white rounded-lg shadow-md p-6">
                <div class="flex items-center">
                    <div class="p-3 bg-purple-100 rounded-full mr-4">
                        <i class="fas fa-users text-purple-600 text-xl"></i>
                    </div>
                    <div>
                        <p class="text-gray-500 text-sm">Users</p>
                        <p class="text-2xl font-bold">${stats.userCount}</p>
                    </div>
                </div>
            </div>
        </c:if>
        
        <div class="bg-white rounded-lg shadow-md p-6">
            <div class="flex items-center">
                <div class="p-3 bg-yellow-100 rounded-full mr-4">
                    <i class="fas fa-dollar-sign text-yellow-600 text-xl"></i>
                </div>
                <div>
                    <p class="text-gray-500 text-sm">Revenue</p>
                    <p class="text-2xl font-bold">
                        <fmt:formatNumber value="${stats.totalRevenue}" type="currency" currencySymbol="$"/>
                    </p>
                </div>
            </div>
        </div>
    </div>
    
    <!-- Quick Links -->
    <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
        <a href="${pageContext.request.contextPath}/admin/products" 
           class="bg-white rounded-lg shadow-md p-6 hover:shadow-lg transition-shadow">
            <div class="text-center">
                <i class="fas fa-car text-4xl text-blue-600 mb-4"></i>
                <h3 class="text-xl font-bold mb-2">Manage Products</h3>
                <p class="text-gray-500">Add, edit, or delete products</p>
            </div>
        </a>
        
        <a href="${pageContext.request.contextPath}/admin/orders" 
           class="bg-white rounded-lg shadow-md p-6 hover:shadow-lg transition-shadow">
            <div class="text-center">
                <i class="fas fa-shopping-cart text-4xl text-green-600 mb-4"></i>
                <h3 class="text-xl font-bold mb-2">Manage Orders</h3>
                <p class="text-gray-500">View and update order status</p>
            </div>
        </a>
        
        <c:if test="${sessionScope.user.role == 'ADMIN'}">
            <a href="${pageContext.request.contextPath}/admin/users" 
               class="bg-white rounded-lg shadow-md p-6 hover:shadow-lg transition-shadow">
                <div class="text-center">
                    <i class="fas fa-users text-4xl text-purple-600 mb-4"></i>
                    <h3 class="text-xl font-bold mb-2">Manage Users</h3>
                    <p class="text-gray-500">View and manage user accounts</p>
                </div>
            </a>
        </c:if>
    </div>
    
    <!-- Recent Orders -->
    <div class="mt-8 bg-white rounded-lg shadow-md overflow-hidden">
        <div class="bg-gray-50 px-6 py-4 border-b">
            <h2 class="font-bold text-lg">Recent Orders</h2>
        </div>
        <c:choose>
            <c:when test="${empty recentOrders}">
                <p class="p-6 text-gray-500 text-center">No orders yet</p>
            </c:when>
            <c:otherwise>
                <table class="w-full">
                    <thead class="bg-gray-100">
                        <tr>
                            <th class="px-4 py-2 text-left">Order ID</th>
                            <th class="px-4 py-2 text-left">Customer</th>
                            <th class="px-4 py-2 text-center">Amount</th>
                            <th class="px-4 py-2 text-center">Status</th>
                            <th class="px-4 py-2 text-center">Date</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${recentOrders}" var="order">
                            <tr class="border-t hover:bg-gray-50">
                                <td class="px-4 py-3">#${order.id}</td>
                                <td class="px-4 py-3">${order.customerName}</td>
                                <td class="px-4 py-3 text-center">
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
                                    <fmt:formatDate value="${order.createdAtDate}" pattern="MMM dd, HH:mm"/>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<jsp:include page="../layouts/footer.jsp"/>
