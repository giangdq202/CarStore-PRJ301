<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="layouts/header.jsp">
    <jsp:param name="title" value="Car Store - Home"/>
</jsp:include>

<!-- Banner -->
<div class="mb-8 rounded-lg overflow-hidden shadow-lg">
    <img src="${pageContext.request.contextPath}/assets/images/banners/banner_01.png" 
         alt="Car Store Banner" 
         class="w-full h-64 object-cover">
</div>

<!-- Search Bar -->
<div class="mb-8">
    <form action="${pageContext.request.contextPath}/" method="get" class="flex gap-4">
        <input type="text" name="search" value="${keyword}" 
               placeholder="Search cars..." 
               class="flex-1 px-4 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500">
        <button type="submit" class="bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700">
            <i class="fas fa-search"></i> Search
        </button>
    </form>
</div>

<!-- Products Grid -->
<c:choose>
    <c:when test="${empty products}">
        <div class="text-center py-12">
            <i class="fas fa-car text-6xl text-gray-300 mb-4"></i>
            <p class="text-gray-500 text-xl">No products found</p>
        </div>
    </c:when>
    <c:otherwise>
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
            <c:forEach var="product" items="${products}">
                <div class="bg-white rounded-lg shadow-md overflow-hidden hover:shadow-xl transition-shadow">
                    <div class="h-48 bg-gray-200 flex items-center justify-center">
                        <c:choose>
                            <c:when test="${not empty product.imageUrl}">
                                <img src="${pageContext.request.contextPath}${product.imageUrl}" alt="${product.name}" class="h-full w-full object-cover">
                            </c:when>
                            <c:otherwise>
                                <i class="fas fa-car text-6xl text-gray-400"></i>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <div class="p-4">
                        <h3 class="text-lg font-semibold text-gray-800 mb-2">${product.name}</h3>
                        <p class="text-gray-600 text-sm mb-2 line-clamp-2">${product.description}</p>
                        <div class="flex justify-between items-center">
                            <span class="text-2xl font-bold text-blue-600">
                                $<fmt:formatNumber value="${product.price}" pattern="#,##0.00"/>
                            </span>
                            <span class="text-sm ${product.inStock ? 'text-green-600' : 'text-red-600'}">
                                ${product.inStock ? 'In Stock' : 'Out of Stock'} (${product.quantity})
                            </span>
                        </div>
                        <form action="${pageContext.request.contextPath}/cart/add" method="post" class="mt-4">
                            <input type="hidden" name="productId" value="${product.id}">
                            <div class="flex gap-2">
                                <input type="number" name="quantity" value="1" min="1" max="${product.quantity}"
                                       class="w-20 px-2 py-2 border rounded text-center" 
                                       ${!product.inStock ? 'disabled' : ''}>
                                <button type="submit" 
                                        class="flex-1 bg-blue-600 text-white py-2 rounded hover:bg-blue-700 disabled:bg-gray-400"
                                        ${!product.inStock ? 'disabled' : ''}>
                                    <i class="fas fa-cart-plus"></i> Add to Cart
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="layouts/footer.jsp"/>
