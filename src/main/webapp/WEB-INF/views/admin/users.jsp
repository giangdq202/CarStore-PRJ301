<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="../layouts/header.jsp">
    <jsp:param name="title" value="Manage Users - Car Store"/>
</jsp:include>

<div class="max-w-6xl mx-auto">
    <h1 class="text-3xl font-bold mb-6">
        <i class="fas fa-users text-blue-600"></i> Manage Users
    </h1>
    
    <!-- Filter -->
    <form action="${pageContext.request.contextPath}/admin/users" method="get" class="mb-6">
        <div class="flex gap-2">
            <select name="role" class="px-4 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500">
                <option value="">All Roles</option>
                <option value="ADMIN" ${role == 'ADMIN' ? 'selected' : ''}>Admin</option>
                <option value="MANAGER" ${role == 'MANAGER' ? 'selected' : ''}>Manager</option>
                <option value="CUSTOMER" ${role == 'CUSTOMER' ? 'selected' : ''}>Customer</option>
            </select>
            <button type="submit" class="bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700">
                Filter
            </button>
        </div>
    </form>
    
    <!-- Users Table -->
    <div class="bg-white rounded-lg shadow-md overflow-hidden">
        <c:choose>
            <c:when test="${empty users}">
                <p class="p-6 text-gray-500 text-center">No users found</p>
            </c:when>
            <c:otherwise>
                <table class="w-full">
                    <thead class="bg-gray-100">
                        <tr>
                            <th class="px-4 py-3 text-left">ID</th>
                            <th class="px-4 py-3 text-left">Username</th>
                            <th class="px-4 py-3 text-left">Full Name</th>
                            <th class="px-4 py-3 text-left">Email</th>
                            <th class="px-4 py-3 text-center">Role</th>
                            <th class="px-4 py-3 text-center">Status</th>
                            <th class="px-4 py-3 text-center">Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${users}" var="user">
                            <tr class="border-t hover:bg-gray-50">
                                <td class="px-4 py-3">${user.id}</td>
                                <td class="px-4 py-3 font-semibold">${user.username}</td>
                                <td class="px-4 py-3">${user.fullName}</td>
                                <td class="px-4 py-3 text-gray-500">${user.email}</td>
                                <td class="px-4 py-3 text-center">
                                    <c:choose>
                                        <c:when test="${user.role == 'ADMIN'}">
                                            <span class="px-2 py-1 bg-red-100 text-red-800 rounded text-sm">Admin</span>
                                        </c:when>
                                        <c:when test="${user.role == 'MANAGER'}">
                                            <span class="px-2 py-1 bg-blue-100 text-blue-800 rounded text-sm">Manager</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="px-2 py-1 bg-gray-100 text-gray-800 rounded text-sm">Customer</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="px-4 py-3 text-center">
                                    <c:choose>
                                        <c:when test="${user.active}">
                                            <span class="px-2 py-1 bg-green-100 text-green-800 rounded text-sm">Active</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="px-2 py-1 bg-red-100 text-red-800 rounded text-sm">Inactive</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="px-4 py-3 text-center">
                                    <c:if test="${user.id != sessionScope.user.id}">
                                        <form action="${pageContext.request.contextPath}/admin/users/toggle-status" method="post" class="inline">
                                            <input type="hidden" name="id" value="${user.id}">
                                            <button type="submit" 
                                                    class="${user.active ? 'text-red-600 hover:text-red-800' : 'text-green-600 hover:text-green-800'}"
                                                    title="${user.active ? 'Deactivate' : 'Activate'}">
                                                <i class="fas ${user.active ? 'fa-ban' : 'fa-check-circle'}"></i>
                                            </button>
                                        </form>
                                    </c:if>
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
