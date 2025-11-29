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
                    <a href="${pageContext.request.contextPath}/" class="hover:text-blue-200">
                        <i class="fas fa-home"></i> Home
                    </a>
                    
                    <a href="${pageContext.request.contextPath}/cart" class="hover:text-blue-200 relative">
                        <i class="fas fa-shopping-cart"></i> Cart
                        <c:if test="${sessionScope.cart != null && sessionScope.cart.size() > 0}">
                            <span class="absolute -top-2 -right-2 bg-red-500 text-xs rounded-full w-5 h-5 flex items-center justify-center">
                                ${sessionScope.cart.size()}
                            </span>
                        </c:if>
                    </a>
                    
                    <c:choose>
                        <c:when test="${sessionScope.user != null}">
                            <div class="flex items-center space-x-4">
                                <span><i class="fas fa-user"></i> ${sessionScope.user.fullName}</span>
                                <c:if test="${sessionScope.user.manager}">
                                    <a href="${pageContext.request.contextPath}/admin" class="hover:text-blue-200">
                                        <i class="fas fa-cog"></i> Admin
                                    </a>
                                </c:if>
                                <a href="${pageContext.request.contextPath}/orders" class="hover:text-blue-200">
                                    <i class="fas fa-box"></i> Orders
                                </a>
                                <a href="${pageContext.request.contextPath}/logout" class="hover:text-blue-200">
                                    <i class="fas fa-sign-out-alt"></i> Logout
                                </a>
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
