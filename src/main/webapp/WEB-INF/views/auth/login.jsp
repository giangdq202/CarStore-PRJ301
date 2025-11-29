<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="../layouts/header.jsp">
    <jsp:param name="title" value="Login - Car Store"/>
</jsp:include>

<div class="max-w-md mx-auto">
    <div class="bg-white rounded-lg shadow-md p-8">
        <h2 class="text-2xl font-bold text-center mb-6">
            <i class="fas fa-sign-in-alt text-blue-600"></i> Login
        </h2>
        
        <c:if test="${not empty error}">
            <div class="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4">
                ${error}
            </div>
        </c:if>
        
        <form action="${pageContext.request.contextPath}/login" method="post">
            <div class="mb-4">
                <label class="block text-gray-700 text-sm font-bold mb-2" for="username">
                    Username
                </label>
                <input type="text" id="username" name="username" value="${username}"
                       class="w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                       required>
            </div>
            
            <div class="mb-6">
                <label class="block text-gray-700 text-sm font-bold mb-2" for="password">
                    Password
                </label>
                <input type="password" id="password" name="password"
                       class="w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                       required>
            </div>
            
            <button type="submit" 
                    class="w-full bg-blue-600 text-white py-2 rounded-lg hover:bg-blue-700 font-bold">
                Login
            </button>
        </form>
        
        <p class="mt-4 text-center text-gray-600">
            Don't have an account? 
            <a href="${pageContext.request.contextPath}/register" class="text-blue-600 hover:underline">Register</a>
        </p>
        
        <div class="mt-6 p-4 bg-gray-100 rounded">
            <p class="text-sm text-gray-600 font-semibold">Demo Accounts:</p>
            <p class="text-xs text-gray-500">Admin: admin / 1</p>
            <p class="text-xs text-gray-500">Manager: manager / 1</p>
            <p class="text-xs text-gray-500">Customer: customer1 / 1</p>
        </div>
    </div>
</div>

<jsp:include page="../layouts/footer.jsp"/>
