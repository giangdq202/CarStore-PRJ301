package com.carstore.controller;

import com.carstore.model.Product;
import com.carstore.repository.ProductRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Home Controller - Trang chủ
 */
@WebServlet(name = "HomeController", urlPatterns = {"", "/home"})
public class HomeController extends BaseController {
    
    private final ProductRepository productRepo = new ProductRepository();
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        // Lấy danh sách sản phẩm
        String keyword = req.getParameter("search");
        List<Product> products;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            products = productRepo.search(keyword.trim());
            req.setAttribute("keyword", keyword);
        } else {
            products = productRepo.findAll();
        }
        
        req.setAttribute("products", products);
        req.setAttribute("cart", getCart(req));
        
        forward(req, resp, "home.jsp");
    }
}
