<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="../layouts/header.jsp">
    <jsp:param name="title" value="${empty product.id ? 'Add Product' : 'Edit Product'} - Car Store"/>
</jsp:include>

<div class="max-w-2xl mx-auto">
    <h1 class="text-3xl font-bold mb-6">
        <i class="fas fa-car text-blue-600"></i> 
        ${empty product.id ? 'Add New Product' : 'Edit Product'}
    </h1>
    
    <c:if test="${not empty errors}">
        <div class="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4">
            <ul class="list-disc list-inside">
                <c:forEach items="${errors}" var="err">
                    <li>${err}</li>
                </c:forEach>
            </ul>
        </div>
    </c:if>
    
    <div class="bg-white rounded-lg shadow-md p-6">
        <form action="${pageContext.request.contextPath}/admin/products/${empty product.id ? 'add' : 'edit'}" method="post">
            <c:if test="${not empty product.id}">
                <input type="hidden" name="id" value="${product.id}">
            </c:if>
            
            <div class="mb-4">
                <label class="block text-gray-700 text-sm font-bold mb-2" for="name">
                    Product Name <span class="text-red-500">*</span>
                </label>
                <input type="text" id="name" name="name" value="${product.name}"
                       class="w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                       required>
            </div>
            
            <div class="mb-4">
                <label class="block text-gray-700 text-sm font-bold mb-2" for="description">
                    Description
                </label>
                <textarea id="description" name="description" rows="4"
                          class="w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500">${product.description}</textarea>
            </div>
            
            <div class="grid grid-cols-2 gap-4 mb-4">
                <div>
                    <label class="block text-gray-700 text-sm font-bold mb-2" for="price">
                        Price ($) <span class="text-red-500">*</span>
                    </label>
                    <input type="number" id="price" name="price" value="${product.price}" step="0.01" min="0"
                           class="w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                           required>
                </div>
                <div>
                    <label class="block text-gray-700 text-sm font-bold mb-2" for="quantity">
                        Quantity <span class="text-red-500">*</span>
                    </label>
                    <input type="number" id="quantity" name="quantity" value="${product.quantity}" min="0"
                           class="w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                           required>
                </div>
            </div>
            
            <div class="mb-4">
                <label class="block text-gray-700 text-sm font-bold mb-2" for="imageUrl">
                    Image URL
                </label>
                <input type="url" id="imageUrl" name="imageUrl" value="${product.imageUrl}"
                       class="w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                       placeholder="https://example.com/image.jpg">
            </div>
            
            <div class="mb-6">
                <label class="flex items-center">
                    <input type="checkbox" name="active" ${product.active ? 'checked' : ''} 
                           class="w-4 h-4 text-blue-600 rounded focus:ring-blue-500">
                    <span class="ml-2 text-gray-700">Active (visible to customers)</span>
                </label>
            </div>
            
            <div class="flex gap-4">
                <button type="submit" 
                        class="flex-1 bg-blue-600 text-white py-2 rounded-lg hover:bg-blue-700 font-bold">
                    <i class="fas fa-save mr-2"></i> ${empty product.id ? 'Add Product' : 'Save Changes'}
                </button>
                <a href="${pageContext.request.contextPath}/admin/products" 
                   class="flex-1 text-center border border-gray-300 py-2 rounded-lg hover:bg-gray-50">
                    Cancel
                </a>
            </div>
        </form>
    </div>
</div>

<jsp:include page="../layouts/footer.jsp"/>
