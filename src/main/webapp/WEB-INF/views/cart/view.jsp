<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="../layouts/header.jsp">
    <jsp:param name="title" value="Shopping Cart - Car Store"/>
</jsp:include>

<div class="max-w-4xl mx-auto">
    <h1 class="text-3xl font-bold mb-6">
        <i class="fas fa-shopping-cart text-blue-600"></i> Your Cart
    </h1>
    
    <c:choose>
        <c:when test="${empty cart or cart.itemCount == 0}">
            <div class="bg-white rounded-lg shadow-md p-8 text-center">
                <i class="fas fa-shopping-cart text-6xl text-gray-300 mb-4"></i>
                <p class="text-gray-500 text-xl mb-4">Your cart is empty</p>
                <a href="${pageContext.request.contextPath}/" 
                   class="inline-block bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700">
                    Continue Shopping
                </a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="bg-white rounded-lg shadow-md overflow-hidden">
                <table class="w-full">
                    <thead class="bg-gray-100">
                        <tr>
                            <th class="px-4 py-3 text-left">Product</th>
                            <th class="px-4 py-3 text-center">Price</th>
                            <th class="px-4 py-3 text-center">Quantity</th>
                            <th class="px-4 py-3 text-center">Subtotal</th>
                            <th class="px-4 py-3 text-center">Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${cart.items}" var="item">
                            <tr class="border-t">
                                <td class="px-4 py-4">
                                    <div class="flex items-center">
                                        <c:choose>
                                            <c:when test="${not empty item.product.imageUrl}">
                                                <img src="${pageContext.request.contextPath}${item.product.imageUrl}" alt="${item.product.name}" 
                                                     class="w-16 h-16 object-cover rounded mr-4">
                                            </c:when>
                                            <c:otherwise>
                                                <div class="w-16 h-16 bg-gray-200 rounded mr-4 flex items-center justify-center">
                                                    <i class="fas fa-car text-gray-400"></i>
                                                </div>
                                            </c:otherwise>
                                        </c:choose>
                                        <div>
                                            <p class="font-semibold">${item.product.name}</p>
                                        </div>
                                    </div>
                                </td>
                                <td class="px-4 py-4 text-center">
                                    <fmt:formatNumber value="${item.product.price}" type="currency" currencySymbol="$"/>
                                </td>
                                <td class="px-4 py-4 text-center">
                                    <form action="${pageContext.request.contextPath}/cart/update" method="post" class="inline-flex items-center">
                                        <input type="hidden" name="productId" value="${item.product.id}">
                                        <button type="button" onclick="updateQty(this, -1)" 
                                                class="px-2 py-1 bg-gray-200 rounded-l hover:bg-gray-300">-</button>
                                        <input type="number" name="quantity" value="${item.quantity}" min="1" max="${item.product.quantity}"
                                               class="w-16 text-center border-t border-b py-1" onchange="this.form.submit()">
                                        <button type="button" onclick="updateQty(this, 1)" 
                                                class="px-2 py-1 bg-gray-200 rounded-r hover:bg-gray-300">+</button>
                                    </form>
                                </td>
                                <td class="px-4 py-4 text-center font-semibold text-blue-600">
                                    <fmt:formatNumber value="${item.subtotal}" type="currency" currencySymbol="$"/>
                                </td>
                                <td class="px-4 py-4 text-center">
                                    <form action="${pageContext.request.contextPath}/cart/remove" method="post">
                                        <input type="hidden" name="productId" value="${item.product.id}">
                                        <button type="submit" class="text-red-500 hover:text-red-700">
                                            <i class="fas fa-trash"></i>
                                        </button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                    <tfoot class="bg-gray-50">
                        <tr class="border-t-2">
                            <td colspan="3" class="px-4 py-4 text-right font-bold text-lg">Total:</td>
                            <td class="px-4 py-4 text-center font-bold text-xl text-blue-600">
                                <fmt:formatNumber value="${cart.total}" type="currency" currencySymbol="$"/>
                            </td>
                            <td></td>
                        </tr>
                    </tfoot>
                </table>
            </div>
            
            <div class="mt-6 flex justify-between">
                <a href="${pageContext.request.contextPath}/" 
                   class="px-6 py-2 border border-blue-600 text-blue-600 rounded-lg hover:bg-blue-50">
                    <i class="fas fa-arrow-left mr-2"></i> Continue Shopping
                </a>
                <a href="${pageContext.request.contextPath}/cart/checkout" 
                   class="px-6 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 font-bold">
                    Proceed to Checkout <i class="fas fa-arrow-right ml-2"></i>
                </a>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<script>
function updateQty(btn, delta) {
    const input = btn.parentElement.querySelector('input[name="quantity"]');
    let val = parseInt(input.value) + delta;
    const min = parseInt(input.min);
    const max = parseInt(input.max);
    if (val >= min && val <= max) {
        input.value = val;
        input.form.submit();
    }
}
</script>

<jsp:include page="../layouts/footer.jsp"/>
