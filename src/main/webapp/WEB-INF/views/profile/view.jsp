<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="../layouts/header.jsp">
    <jsp:param name="title" value="My Profile - Car Store"/>
</jsp:include>

<div class="max-w-4xl mx-auto">
    <h1 class="text-3xl font-bold mb-6">
        <i class="fas fa-user-circle text-blue-600"></i> My Profile
    </h1>
    
    <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
        <!-- Profile Card -->
        <div class="md:col-span-1">
            <div class="bg-white rounded-lg shadow-md p-6 text-center">
                <div class="w-24 h-24 mx-auto bg-blue-100 rounded-full flex items-center justify-center mb-4">
                    <i class="fas fa-user text-4xl text-blue-600"></i>
                </div>
                <h2 class="text-xl font-bold">${sessionScope.user.fullName}</h2>
                <p class="text-gray-500">@${sessionScope.user.username}</p>
                
                <div class="mt-4">
                    <c:choose>
                        <c:when test="${sessionScope.user.role == 'ADMIN'}">
                            <span class="px-3 py-1 bg-red-100 text-red-800 rounded-full text-sm font-medium">
                                <i class="fas fa-shield-alt"></i> Administrator
                            </span>
                        </c:when>
                        <c:when test="${sessionScope.user.role == 'MANAGER'}">
                            <span class="px-3 py-1 bg-purple-100 text-purple-800 rounded-full text-sm font-medium">
                                <i class="fas fa-user-tie"></i> Manager
                            </span>
                        </c:when>
                        <c:otherwise>
                            <span class="px-3 py-1 bg-blue-100 text-blue-800 rounded-full text-sm font-medium">
                                <i class="fas fa-user"></i> Customer
                            </span>
                        </c:otherwise>
                    </c:choose>
                </div>
                
                <div class="mt-6 space-y-2">
                    <a href="${pageContext.request.contextPath}/profile/edit" 
                       class="block w-full bg-blue-600 text-white py-2 rounded hover:bg-blue-700">
                        <i class="fas fa-edit"></i> Edit Profile
                    </a>
                    <a href="${pageContext.request.contextPath}/profile/password" 
                       class="block w-full bg-gray-600 text-white py-2 rounded hover:bg-gray-700">
                        <i class="fas fa-key"></i> Change Password
                    </a>
                </div>
            </div>
        </div>
        
        <!-- Profile Details -->
        <div class="md:col-span-2">
            <div class="bg-white rounded-lg shadow-md p-6">
                <h3 class="text-lg font-bold mb-4 border-b pb-2">Account Information</h3>
                
                <div class="space-y-4">
                    <div class="flex justify-between items-center py-2 border-b">
                        <span class="text-gray-600">Username</span>
                        <span class="font-medium">${sessionScope.user.username}</span>
                    </div>
                    
                    <div class="flex justify-between items-center py-2 border-b">
                        <span class="text-gray-600">Full Name</span>
                        <span class="font-medium">${sessionScope.user.fullName}</span>
                    </div>
                    
                    <div class="flex justify-between items-center py-2 border-b">
                        <span class="text-gray-600">Email</span>
                        <span class="font-medium">${not empty sessionScope.user.email ? sessionScope.user.email : 'Not set'}</span>
                    </div>
                    
                    <div class="flex justify-between items-center py-2 border-b">
                        <span class="text-gray-600">Role</span>
                        <span class="font-medium">${sessionScope.user.role}</span>
                    </div>
                    
                    <div class="flex justify-between items-center py-2">
                        <span class="text-gray-600">Account Status</span>
                        <span class="px-2 py-1 bg-green-100 text-green-800 rounded text-sm">Active</span>
                    </div>
                </div>
            </div>
            
            <!-- Quick Actions based on Role -->
            <div class="bg-white rounded-lg shadow-md p-6 mt-6">
                <h3 class="text-lg font-bold mb-4 border-b pb-2">Quick Actions</h3>
                
                <div class="grid grid-cols-2 gap-4">
                    <a href="${pageContext.request.contextPath}/" 
                       class="flex items-center p-4 bg-gray-50 rounded-lg hover:bg-gray-100">
                        <i class="fas fa-home text-2xl text-blue-600 mr-3"></i>
                        <div>
                            <p class="font-medium">Browse Cars</p>
                            <p class="text-sm text-gray-500">View all products</p>
                        </div>
                    </a>
                    
                    <a href="${pageContext.request.contextPath}/orders" 
                       class="flex items-center p-4 bg-gray-50 rounded-lg hover:bg-gray-100">
                        <i class="fas fa-box text-2xl text-green-600 mr-3"></i>
                        <div>
                            <p class="font-medium">My Orders</p>
                            <p class="text-sm text-gray-500">View order history</p>
                        </div>
                    </a>
                    
                    <a href="${pageContext.request.contextPath}/cart" 
                       class="flex items-center p-4 bg-gray-50 rounded-lg hover:bg-gray-100">
                        <i class="fas fa-shopping-cart text-2xl text-orange-600 mr-3"></i>
                        <div>
                            <p class="font-medium">Shopping Cart</p>
                            <p class="text-sm text-gray-500">View cart items</p>
                        </div>
                    </a>
                    
                    <c:if test="${sessionScope.user.manager}">
                        <a href="${pageContext.request.contextPath}/admin" 
                           class="flex items-center p-4 bg-gray-50 rounded-lg hover:bg-gray-100">
                            <i class="fas fa-cog text-2xl text-purple-600 mr-3"></i>
                            <div>
                                <p class="font-medium">Admin Panel</p>
                                <p class="text-sm text-gray-500">Manage store</p>
                            </div>
                        </a>
                    </c:if>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="../layouts/footer.jsp"/>
