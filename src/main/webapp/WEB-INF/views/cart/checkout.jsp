<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="../layouts/header.jsp">
    <jsp:param name="title" value="Checkout - Car Store"/>
</jsp:include>

<div class="max-w-4xl mx-auto">
    <h1 class="text-3xl font-bold mb-6">
        <i class="fas fa-credit-card text-blue-600"></i> Checkout
    </h1>
    
    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
        <!-- Order Summary -->
        <div class="bg-white rounded-lg shadow-md p-6">
            <h2 class="text-xl font-bold mb-4">Order Summary</h2>
            
            <div class="space-y-4">
                <c:forEach items="${cart.items}" var="item">
                    <div class="flex justify-between items-center pb-2 border-b">
                        <div class="flex items-center">
                            <c:choose>
                                <c:when test="${not empty item.product.imageUrl}">
                                    <img src="${pageContext.request.contextPath}${item.product.imageUrl}" alt="${item.product.name}" 
                                         class="w-12 h-12 object-cover rounded mr-3">
                                </c:when>
                                <c:otherwise>
                                    <div class="w-12 h-12 bg-gray-200 rounded mr-3 flex items-center justify-center">
                                        <i class="fas fa-car text-gray-400"></i>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                            <div>
                                <p class="font-semibold text-sm">${item.product.name}</p>
                                <p class="text-gray-500 text-xs">Qty: ${item.quantity}</p>
                            </div>
                        </div>
                        <p class="font-semibold">
                            <fmt:formatNumber value="${item.subtotal}" type="currency" currencySymbol="$"/>
                        </p>
                    </div>
                </c:forEach>
            </div>
            
            <div class="mt-6 pt-4 border-t-2">
                <div class="flex justify-between items-center">
                    <span class="text-lg font-bold">Total:</span>
                    <span class="text-2xl font-bold text-blue-600">
                        <fmt:formatNumber value="${cart.total}" type="currency" currencySymbol="$"/>
                    </span>
                </div>
            </div>
        </div>
        
        <!-- Confirm Order -->
        <div class="bg-white rounded-lg shadow-md p-6">
            <h2 class="text-xl font-bold mb-4">Confirm Your Order</h2>
            
            <div class="mb-6">
                <h3 class="font-semibold text-gray-700 mb-2">Customer Information</h3>
                <p><i class="fas fa-user mr-2 text-gray-500"></i> ${sessionScope.user.fullName}</p>
                <p><i class="fas fa-envelope mr-2 text-gray-500"></i> ${sessionScope.user.email}</p>
            </div>
            
            <div class="bg-yellow-50 border border-yellow-200 rounded p-4 mb-6">
                <p class="text-yellow-700 text-sm">
                    <i class="fas fa-info-circle mr-2"></i>
                    By placing this order, you agree to our terms and conditions.
                </p>
            </div>
            
            <form action="${pageContext.request.contextPath}/cart/checkout" method="post">
                <button type="submit" 
                        class="w-full bg-green-600 text-white py-3 rounded-lg hover:bg-green-700 font-bold text-lg">
                    <i class="fas fa-check-circle mr-2"></i> Place Order
                </button>
            </form>
            
            <a href="${pageContext.request.contextPath}/cart" 
               class="block text-center mt-4 text-gray-600 hover:text-gray-800">
                <i class="fas fa-arrow-left mr-2"></i> Back to Cart
            </a>
        </div>
    </div>
</div>

<jsp:include page="../layouts/footer.jsp"/>
