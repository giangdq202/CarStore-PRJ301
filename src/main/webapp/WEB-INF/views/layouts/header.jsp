<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${param.title != null ? param.title : 'Car Store'}</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body class="bg-gray-100 min-h-screen">
    <!-- Navigation -->
    <nav class="bg-blue-600 text-white shadow-lg">
        <div class="container mx-auto px-4">
            <div class="flex justify-between items-center py-4">
                <a href="${pageContext.request.contextPath}/" class="text-2xl font-bold">
                    <i class="fas fa-car"></i> CarStore
                </a>
                
                <div class="flex items-center space-x-6">
                    <%-- Manager/Admin: Show Dashboard instead of Home --%>
                    <c:choose>
                        <c:when test="${sessionScope.user != null && sessionScope.user.manager}">
                            <a href="${pageContext.request.contextPath}/admin" class="hover:text-blue-200">
                                <i class="fas fa-tachometer-alt"></i> Dashboard
                            </a>
                        </c:when>
                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/" class="hover:text-blue-200">
                                <i class="fas fa-home"></i> Home
                            </a>
                        </c:otherwise>
                    </c:choose>
                    
                    <%-- Hide Cart for Manager/Admin --%>
                    <c:if test="${sessionScope.user == null || !sessionScope.user.manager}">
                        <a href="${pageContext.request.contextPath}/cart" class="hover:text-blue-200 relative">
                            <i class="fas fa-shopping-cart"></i> Cart
                            <c:if test="${sessionScope.cart != null && sessionScope.cart.size() > 0}">
                                <span class="absolute -top-2 -right-2 bg-red-500 text-xs rounded-full w-5 h-5 flex items-center justify-center">
                                    ${sessionScope.cart.size()}
                                </span>
                            </c:if>
                        </a>
                    </c:if>
                    
                    <%-- Quick links for Manager/Admin --%>
                    <c:if test="${sessionScope.user != null && sessionScope.user.manager}">
                        <a href="${pageContext.request.contextPath}/admin/products" class="hover:text-blue-200">
                            <i class="fas fa-boxes"></i> Products
                        </a>
                        <a href="${pageContext.request.contextPath}/admin/orders" class="hover:text-blue-200">
                            <i class="fas fa-clipboard-list"></i> Orders
                        </a>
                    </c:if>
                    
                    <c:choose>
                        <c:when test="${sessionScope.user != null}">
                            <div class="flex items-center space-x-4">
                                <%-- Role Badge --%>
                                <c:choose>
                                    <c:when test="${sessionScope.user.role == 'ADMIN'}">
                                        <span class="px-2 py-1 bg-red-500 rounded text-xs font-bold">ADMIN</span>
                                    </c:when>
                                    <c:when test="${sessionScope.user.role == 'MANAGER'}">
                                        <span class="px-2 py-1 bg-purple-500 rounded text-xs font-bold">MANAGER</span>
                                    </c:when>
                                </c:choose>
                                
                                <%-- User Dropdown --%>
                                <div class="relative group">
                                    <button class="flex items-center hover:text-blue-200 py-2">
                                        <i class="fas fa-user-circle mr-1"></i> ${sessionScope.user.fullName}
                                        <i class="fas fa-chevron-down ml-1 text-xs"></i>
                                    </button>
                                    <div class="absolute right-0 top-full w-48 bg-white rounded-md shadow-lg py-1 z-50 invisible opacity-0 group-hover:visible group-hover:opacity-100 transition-all duration-200">
                                        <a href="${pageContext.request.contextPath}/profile" 
                                           class="block px-4 py-2 text-gray-700 hover:bg-gray-100">
                                            <i class="fas fa-user mr-2"></i> My Profile
                                        </a>
                                        <a href="${pageContext.request.contextPath}/orders" 
                                           class="block px-4 py-2 text-gray-700 hover:bg-gray-100">
                                            <i class="fas fa-box mr-2"></i> My Orders
                                        </a>
                                        <c:if test="${sessionScope.user.manager}">
                                            <hr class="my-1">
                                            <a href="${pageContext.request.contextPath}/admin" 
                                               class="block px-4 py-2 text-purple-700 hover:bg-gray-100">
                                                <i class="fas fa-cog mr-2"></i> Admin Panel
                                            </a>
                                        </c:if>
                                        <hr class="my-1">
                                        <a href="${pageContext.request.contextPath}/logout" 
                                           class="block px-4 py-2 text-red-600 hover:bg-gray-100">
                                            <i class="fas fa-sign-out-alt mr-2"></i> Logout
                                        </a>
                                    </div>
                                </div>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/login" class="hover:text-blue-200">
                                <i class="fas fa-sign-in-alt"></i> Login
                            </a>
                            <a href="${pageContext.request.contextPath}/register" class="bg-white text-blue-600 px-4 py-2 rounded hover:bg-blue-100">
                                Register
                            </a>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </nav>
    
    <!-- Flash Messages -->
    <c:if test="${sessionScope.flash_success != null}">
        <div class="container mx-auto px-4 mt-4">
            <div class="bg-green-100 border border-green-400 text-green-700 px-4 py-3 rounded relative" role="alert">
                <span>${sessionScope.flash_success}</span>
                <c:remove var="flash_success" scope="session"/>
            </div>
        </div>
    </c:if>
    <c:if test="${sessionScope.flash_error != null}">
        <div class="container mx-auto px-4 mt-4">
            <div class="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded relative" role="alert">
                <span>${sessionScope.flash_error}</span>
                <c:remove var="flash_error" scope="session"/>
            </div>
        </div>
    </c:if>
    
    <!-- Main Content -->
    <main class="container mx-auto px-4 py-8">
