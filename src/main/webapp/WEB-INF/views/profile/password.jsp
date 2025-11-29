<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="../layouts/header.jsp">
    <jsp:param name="title" value="Change Password - Car Store"/>
</jsp:include>

<div class="max-w-md mx-auto">
    <div class="bg-white rounded-lg shadow-md p-8">
        <h2 class="text-2xl font-bold text-center mb-6">
            <i class="fas fa-key text-blue-600"></i> Change Password
        </h2>
        
        <c:if test="${not empty errors}">
            <div class="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4">
                <ul class="list-disc list-inside">
                    <c:forEach items="${errors}" var="error">
                        <li>${error}</li>
                    </c:forEach>
                </ul>
            </div>
        </c:if>
        
        <form action="${pageContext.request.contextPath}/profile/password" method="post">
            <div class="mb-4">
                <label class="block text-gray-700 text-sm font-bold mb-2" for="currentPassword">
                    Current Password *
                </label>
                <input type="password" id="currentPassword" name="currentPassword"
                       class="w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                       required>
            </div>
            
            <div class="mb-4">
                <label class="block text-gray-700 text-sm font-bold mb-2" for="newPassword">
                    New Password *
                </label>
                <input type="password" id="newPassword" name="newPassword"
                       class="w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                       required minlength="4">
                <p class="text-xs text-gray-500 mt-1">At least 4 characters</p>
            </div>
            
            <div class="mb-6">
                <label class="block text-gray-700 text-sm font-bold mb-2" for="confirmPassword">
                    Confirm New Password *
                </label>
                <input type="password" id="confirmPassword" name="confirmPassword"
                       class="w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                       required>
            </div>
            
            <div class="flex gap-4">
                <a href="${pageContext.request.contextPath}/profile" 
                   class="flex-1 text-center bg-gray-500 text-white py-2 rounded-lg hover:bg-gray-600">
                    Cancel
                </a>
                <button type="submit" 
                        class="flex-1 bg-blue-600 text-white py-2 rounded-lg hover:bg-blue-700 font-bold">
                    Change Password
                </button>
            </div>
        </form>
    </div>
</div>

<jsp:include page="../layouts/footer.jsp"/>
