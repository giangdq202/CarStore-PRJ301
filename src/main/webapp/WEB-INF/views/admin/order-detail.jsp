<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="../layouts/header.jsp">
    <jsp:param name="title" value="Order Details - Admin - Car Store"/>
</jsp:include>

<div class="max-w-4xl mx-auto">
    <div class="mb-6">
        <a href="${pageContext.request.contextPath}/admin/orders" class="text-blue-600 hover:underline">
            <i class="fas fa-arrow-left mr-2"></i> Back to Orders
        </a>
    </div>
    
    <div class="bg-white rounded-lg shadow-md overflow-hidden">
        <div class="bg-gray-50 px-6 py-4 border-b">
            <div class="flex justify-between items-center">
                <div>
                    <h1 class="text-2xl font-bold">Order #${order.id}</h1>
                    <p class="text-gray-500">Customer: <span class="font-semibold">${order.customerName}</span></p>
                </div>
                <div class="flex items-center gap-4">
                    <c:choose>
                        <c:when test="${order.status == 'PENDING'}">
                            <span class="px-4 py-2 bg-yellow-100 text-yellow-800 rounded-full font-semibold">Pending</span>
                        </c:when>
                        <c:when test="${order.status == 'CONFIRMED'}">
                            <span class="px-4 py-2 bg-blue-100 text-blue-800 rounded-full font-semibold">Confirmed</span>
                        </c:when>
                        <c:when test="${order.status == 'SHIPPING'}">
                            <span class="px-4 py-2 bg-purple-100 text-purple-800 rounded-full font-semibold">Shipping</span>
                        </c:when>
                        <c:when test="${order.status == 'COMPLETED'}">
                            <span class="px-4 py-2 bg-green-100 text-green-800 rounded-full font-semibold">Completed</span>
                        </c:when>
                        <c:when test="${order.status == 'CANCELLED'}">
                            <span class="px-4 py-2 bg-red-100 text-red-800 rounded-full font-semibold">Cancelled</span>
                        </c:when>
                    </c:choose>
                </div>
            </div>
            <p class="text-gray-500 mt-2">
                <i class="fas fa-calendar mr-2"></i>
                Placed on <fmt:formatDate value="${order.createdAtDate}" pattern="MMMM dd, yyyy 'at' HH:mm"/>
            </p>
        </div>
        
        <div class="p-6">
            <!-- Update Status -->
            <c:if test="${order.status != 'COMPLETED' and order.status != 'CANCELLED'}">
                <div class="mb-6 p-4 bg-blue-50 rounded-lg">
                    <form action="${pageContext.request.contextPath}/admin/orders/update-status" method="post" class="flex items-center gap-4">
                        <input type="hidden" name="id" value="${order.id}">
                        <label class="font-semibold">Update Status:</label>
                        <select name="status" class="border rounded px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500">
                            <c:if test="${order.status == 'PENDING'}">
                                <option value="CONFIRMED">Confirm Order</option>
                            </c:if>
                            <c:if test="${order.status == 'CONFIRMED'}">
                                <option value="SHIPPING">Mark as Shipping</option>
                            </c:if>
                            <c:if test="${order.status == 'SHIPPING'}">
                                <option value="COMPLETED">Mark as Completed</option>
                            </c:if>
                            <option value="CANCELLED">Cancel Order</option>
                        </select>
                        <button type="submit" class="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700">
                            Update
                        </button>
                    </form>
                </div>
            </c:if>
            
            <h2 class="font-bold text-lg mb-4">Order Items</h2>
            <table class="w-full">
                <thead class="bg-gray-100">
                    <tr>
                        <th class="px-4 py-2 text-left">Product</th>
                        <th class="px-4 py-2 text-center">Price</th>
                        <th class="px-4 py-2 text-center">Quantity</th>
                        <th class="px-4 py-2 text-right">Subtotal</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${order.items}" var="item">
                        <tr class="border-t">
                            <td class="px-4 py-3">
                                <div class="flex items-center">
                                    <img src="${pageContext.request.contextPath}/assets/images/products/car${(item.productId % 2) + 1}.jpg" 
                                         alt="${item.productName}" 
                                         class="w-12 h-12 object-cover rounded mr-3"
                                         onerror="this.src='${pageContext.request.contextPath}/assets/images/products/car1.jpg'">
                                    <span class="font-semibold">${item.productName}</span>
                                </div>
                            </td>
                            <td class="px-4 py-3 text-center">
                                <fmt:formatNumber value="${item.price}" type="currency" currencySymbol="$"/>
                            </td>
                            <td class="px-4 py-3 text-center">${item.quantity}</td>
                            <td class="px-4 py-3 text-right font-semibold">
                                <fmt:formatNumber value="${item.price * item.quantity}" type="currency" currencySymbol="$"/>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
                <tfoot class="bg-gray-50">
                    <tr class="border-t-2">
                        <td colspan="3" class="px-4 py-4 text-right font-bold text-lg">Total:</td>
                        <td class="px-4 py-4 text-right font-bold text-xl text-blue-600">
                            <fmt:formatNumber value="${order.totalAmount}" type="currency" currencySymbol="$"/>
                        </td>
                    </tr>
                </tfoot>
            </table>
        </div>
    </div>
</div>

<jsp:include page="../layouts/footer.jsp"/>
