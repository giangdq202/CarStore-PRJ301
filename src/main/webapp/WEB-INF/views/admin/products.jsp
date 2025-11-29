<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="../layouts/header.jsp">
    <jsp:param name="title" value="Manage Products - Car Store"/>
</jsp:include>

<div class="max-w-6xl mx-auto">
    <div class="flex justify-between items-center mb-6">
        <h1 class="text-3xl font-bold">
            <i class="fas fa-car text-blue-600"></i> Manage Products
        </h1>
        <a href="${pageContext.request.contextPath}/admin/products/add" 
           class="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700">
            <i class="fas fa-plus mr-2"></i> Add Product
        </a>
    </div>
    
    <!-- Search -->
    <form action="${pageContext.request.contextPath}/admin/products" method="get" class="mb-6">
        <div class="flex gap-2">
            <input type="text" name="search" value="${search}" placeholder="Search products..."
                   class="flex-1 px-4 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500">
            <button type="submit" class="bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700">
                <i class="fas fa-search"></i>
            </button>
        </div>
    </form>
    
    <!-- Products Table -->
    <div class="bg-white rounded-lg shadow-md overflow-hidden">
        <c:choose>
            <c:when test="${empty products}">
                <p class="p-6 text-gray-500 text-center">No products found</p>
            </c:when>
            <c:otherwise>
                <table class="w-full">
                    <thead class="bg-gray-100">
                        <tr>
                            <th class="px-4 py-3 text-left">Product</th>
                            <th class="px-4 py-3 text-center">Price</th>
                            <th class="px-4 py-3 text-center">Quantity</th>
                            <th class="px-4 py-3 text-center">Status</th>
                            <th class="px-4 py-3 text-center">Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${products}" var="product">
                            <tr class="border-t hover:bg-gray-50">
                                <td class="px-4 py-3">
                                    <div class="flex items-center">
                                        <img src="${pageContext.request.contextPath}/assets/images/products/car${(product.id % 2) + 1}.jpg" 
                                             alt="${product.name}" 
                                             class="w-12 h-12 object-cover rounded mr-3"
                                             onerror="this.src='${pageContext.request.contextPath}/assets/images/products/car1.jpg'">
                                        <div>
                                            <p class="font-semibold">${product.name}</p>
                                            <p class="text-gray-500 text-sm truncate max-w-xs">${product.description}</p>
                                        </div>
                                    </div>
                                </td>
                                <td class="px-4 py-3 text-center">
                                    <fmt:formatNumber value="${product.price}" type="currency" currencySymbol="$"/>
                                </td>
                                <td class="px-4 py-3 text-center">${product.quantity}</td>
                                <td class="px-4 py-3 text-center">
                                    <c:choose>
                                        <c:when test="${product.active}">
                                            <span class="px-2 py-1 bg-green-100 text-green-800 rounded text-sm">Active</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="px-2 py-1 bg-red-100 text-red-800 rounded text-sm">Inactive</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="px-4 py-3 text-center">
                                    <a href="${pageContext.request.contextPath}/admin/products/edit?id=${product.id}" 
                                       class="text-blue-600 hover:text-blue-800 mr-3">
                                        <i class="fas fa-edit"></i>
                                    </a>
                                    <form action="${pageContext.request.contextPath}/admin/products/delete" method="post" 
                                          class="inline" onsubmit="return confirm('Are you sure you want to delete this product?')">
                                        <input type="hidden" name="id" value="${product.id}">
                                        <button type="submit" class="text-red-600 hover:text-red-800">
                                            <i class="fas fa-trash"></i>
                                        </button>
                                    </form>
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
