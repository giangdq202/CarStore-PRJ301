<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="layouts/header.jsp">
    <jsp:param name="title" value="Car Store - Home"/>
</jsp:include>

<!-- Welcome Banner with Role-based greeting -->
<c:if test="${sessionScope.user != null}">
    <div class="mb-6 p-4 rounded-lg 
        <c:choose>
            <c:when test="${sessionScope.user.role == 'ADMIN'}">bg-gradient-to-r from-red-500 to-red-600</c:when>
            <c:when test="${sessionScope.user.role == 'MANAGER'}">bg-gradient-to-r from-purple-500 to-purple-600</c:when>
            <c:otherwise>bg-gradient-to-r from-blue-500 to-blue-600</c:otherwise>
        </c:choose> text-white shadow-lg">
        <div class="flex items-center justify-between">
            <div>
                <h2 class="text-xl font-bold">
                    Welcome back, ${sessionScope.user.fullName}! 
                    <c:choose>
                        <c:when test="${sessionScope.user.role == 'ADMIN'}">👑</c:when>
                        <c:when test="${sessionScope.user.role == 'MANAGER'}">⭐</c:when>
                        <c:otherwise>🚗</c:otherwise>
                    </c:choose>
                </h2>
                <p class="text-sm opacity-90">
                    <c:choose>
                        <c:when test="${sessionScope.user.role == 'ADMIN'}">
                            You have full administrative access to manage the store.
                        </c:when>
                        <c:when test="${sessionScope.user.role == 'MANAGER'}">
                            You can manage products, orders, and view reports.
                        </c:when>
                        <c:otherwise>
                            Browse our collection and find your dream car!
                        </c:otherwise>
                    </c:choose>
                </p>
            </div>
            <div class="flex gap-2">
                <c:if test="${sessionScope.user.manager}">
                    <a href="${pageContext.request.contextPath}/admin" 
                       class="px-4 py-2 bg-white bg-opacity-20 rounded-lg hover:bg-opacity-30 transition">
                        <i class="fas fa-cog"></i> Admin Panel
                    </a>
                </c:if>
                <a href="${pageContext.request.contextPath}/profile" 
                   class="px-4 py-2 bg-white bg-opacity-20 rounded-lg hover:bg-opacity-30 transition">
                    <i class="fas fa-user"></i> My Profile
                </a>
            </div>
        </div>
    </div>
</c:if>

<!-- Banner -->
<div class="mb-8 rounded-lg overflow-hidden shadow-lg relative">
    <img src="${pageContext.request.contextPath}/assets/images/banners/banner_01.png" 
         alt="Car Store Banner" 
         class="w-full h-64 object-cover"
         onerror="this.style.display='none'; this.parentElement.classList.add('bg-gradient-to-r', 'from-blue-600', 'to-blue-800', 'h-64', 'flex', 'items-center', 'justify-center');">
    <div class="absolute inset-0 bg-gradient-to-r from-black/50 to-transparent flex items-center">
        <div class="text-white p-8">
            <h1 class="text-4xl font-bold mb-2">Find Your Dream Car</h1>
            <p class="text-lg opacity-90">Premium quality vehicles at the best prices</p>
        </div>
    </div>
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
        <!-- Product Count -->
        <div class="mb-4 text-gray-600">
            Showing ${(currentPage - 1) * pageSize + 1} - ${(currentPage - 1) * pageSize + products.size()} of ${totalProducts} products
        </div>
        
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
            <c:forEach var="product" items="${products}">
                <div class="bg-white rounded-lg shadow-md overflow-hidden hover:shadow-xl transition-shadow">
                    <div class="h-48 bg-gray-200 flex items-center justify-center">
                        <%-- Random image based on product id --%>
                        <img src="${pageContext.request.contextPath}/assets/images/products/car${(product.id % 2) + 1}.jpg" 
                             alt="${product.name}" 
                             class="h-full w-full object-cover"
                             onerror="this.style.display='none'; this.nextElementSibling.style.display='flex';">
                        <i class="fas fa-car text-6xl text-gray-400" style="display:none;"></i>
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
                        
                        <%-- Manager/Admin: Show Edit button instead of Add to Cart --%>
                        <c:choose>
                            <c:when test="${sessionScope.user != null && sessionScope.user.manager}">
                                <div class="mt-4 flex gap-2">
                                    <a href="${pageContext.request.contextPath}/admin/products/edit?id=${product.id}" 
                                       class="flex-1 bg-purple-600 text-white py-2 rounded hover:bg-purple-700 text-center">
                                        <i class="fas fa-edit"></i> Edit
                                    </a>
                                    <a href="${pageContext.request.contextPath}/admin/products" 
                                       class="flex-1 bg-gray-600 text-white py-2 rounded hover:bg-gray-700 text-center">
                                        <i class="fas fa-cog"></i> Manage
                                    </a>
                                </div>
                            </c:when>
                            <c:otherwise>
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
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </c:forEach>
        </div>
        
        <!-- Pagination -->
        <c:if test="${totalPages > 1}">
            <div class="mt-8 flex justify-center">
                <nav class="flex items-center gap-2">
                    <%-- Previous Button --%>
                    <c:choose>
                        <c:when test="${currentPage > 1}">
                            <a href="${pageContext.request.contextPath}/?page=${currentPage - 1}${not empty keyword ? '&search='.concat(keyword) : ''}" 
                               class="px-4 py-2 bg-white border rounded-lg hover:bg-gray-100">
                                <i class="fas fa-chevron-left"></i> Previous
                            </a>
                        </c:when>
                        <c:otherwise>
                            <span class="px-4 py-2 bg-gray-100 border rounded-lg text-gray-400 cursor-not-allowed">
                                <i class="fas fa-chevron-left"></i> Previous
                            </span>
                        </c:otherwise>
                    </c:choose>
                    
                    <%-- Page Numbers --%>
                    <c:forEach begin="1" end="${totalPages}" var="i">
                        <c:choose>
                            <c:when test="${i == currentPage}">
                                <span class="px-4 py-2 bg-blue-600 text-white rounded-lg">${i}</span>
                            </c:when>
                            <c:otherwise>
                                <a href="${pageContext.request.contextPath}/?page=${i}${not empty keyword ? '&search='.concat(keyword) : ''}" 
                                   class="px-4 py-2 bg-white border rounded-lg hover:bg-gray-100">${i}</a>
                            </c:otherwise>
                        </c:choose>
                    </c:forEach>
                    
                    <%-- Next Button --%>
                    <c:choose>
                        <c:when test="${currentPage < totalPages}">
                            <a href="${pageContext.request.contextPath}/?page=${currentPage + 1}${not empty keyword ? '&search='.concat(keyword) : ''}" 
                               class="px-4 py-2 bg-white border rounded-lg hover:bg-gray-100">
                                Next <i class="fas fa-chevron-right"></i>
                            </a>
                        </c:when>
                        <c:otherwise>
                            <span class="px-4 py-2 bg-gray-100 border rounded-lg text-gray-400 cursor-not-allowed">
                                Next <i class="fas fa-chevron-right"></i>
                            </span>
                        </c:otherwise>
                    </c:choose>
                </nav>
            </div>
        </c:if>
    </c:otherwise>
</c:choose>

<jsp:include page="layouts/footer.jsp"/>
