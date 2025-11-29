<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="../layouts/header.jsp">
    <jsp:param name="title" value="Edit Profile - Car Store"/>
</jsp:include>

<div class="max-w-md mx-auto">
    <div class="bg-white rounded-lg shadow-md p-8">
        <h2 class="text-2xl font-bold text-center mb-6">
            <i class="fas fa-user-edit text-blue-600"></i> Edit Profile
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
        
        <form action="${pageContext.request.contextPath}/profile/edit" method="post">
            <div class="mb-4">
                <label class="block text-gray-700 text-sm font-bold mb-2" for="username">
                    Username
                </label>
                <input type="text" id="username" value="${sessionScope.user.username}"
                       class="w-full px-3 py-2 border rounded-lg bg-gray-100 cursor-not-allowed"
                       disabled>
                <p class="text-xs text-gray-500 mt-1">Username cannot be changed</p>
            </div>
            
            <div class="mb-4">
                <label class="block text-gray-700 text-sm font-bold mb-2" for="fullName">
                    Full Name *
                </label>
                <input type="text" id="fullName" name="fullName" 
                       value="${sessionScope.user.fullName}"
                       class="w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                       required>
            </div>
            
            <div class="mb-6">
                <label class="block text-gray-700 text-sm font-bold mb-2" for="email">
                    Email
                </label>
                <input type="email" id="email" name="email" 
                       value="${sessionScope.user.email}"
                       class="w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                       placeholder="your@email.com">
            </div>
            
            <div class="flex gap-4">
                <a href="${pageContext.request.contextPath}/profile" 
                   class="flex-1 text-center bg-gray-500 text-white py-2 rounded-lg hover:bg-gray-600">
                    Cancel
                </a>
                <button type="submit" 
                        class="flex-1 bg-blue-600 text-white py-2 rounded-lg hover:bg-blue-700 font-bold">
                    Save Changes
                </button>
            </div>
        </form>
    </div>
</div>

<jsp:include page="../layouts/footer.jsp"/>
