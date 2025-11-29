package com.carstore.controller;

import com.carstore.model.Product;
import com.carstore.repository.ProductRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.carstore.model.User;
import java.io.IOException;
import java.util.List;

/**
 * Home Controller - Trang chủ với phân trang
 */
@WebServlet(name = "HomeController", urlPatterns = {"", "/home"})
public class HomeController extends BaseController {
    
    private static final int PAGE_SIZE = 8;
    private final ProductRepository productRepo = new ProductRepository();
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        // Redirect Manager/Admin to Admin dashboard
        User user = getCurrentUser(req);
        if (user != null && user.isManager()) {
            resp.sendRedirect(req.getContextPath() + "/admin");
            return;
        }
        
        // Pagination params
        int page = parseInt(req.getParameter("page"), 1);
        if (page < 1) page = 1;
        
        String keyword = req.getParameter("search");
        List<Product> products;
        int totalProducts;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            keyword = keyword.trim();
            products = productRepo.searchPaginated(keyword, page, PAGE_SIZE);
            totalProducts = productRepo.countSearch(keyword);
            req.setAttribute("keyword", keyword);
        } else {
            products = productRepo.findAllPaginated(page, PAGE_SIZE);
            totalProducts = productRepo.countAll();
        }
        
        // Calculate pagination info
        int totalPages = (int) Math.ceil((double) totalProducts / PAGE_SIZE);
        
        req.setAttribute("products", products);
        req.setAttribute("cart", getCart(req));
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("totalProducts", totalProducts);
        req.setAttribute("pageSize", PAGE_SIZE);
        
        forward(req, resp, "home.jsp");
    }
}
