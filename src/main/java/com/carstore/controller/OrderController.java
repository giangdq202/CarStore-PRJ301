package com.carstore.controller;

import com.carstore.model.Order;
import com.carstore.model.User;
import com.carstore.repository.OrderRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Order Controller - Xem đơn hàng của user
 */
@WebServlet(name = "OrderController", urlPatterns = {"/orders", "/orders/*"})
public class OrderController extends BaseController {
    
    private final OrderRepository orderRepo = new OrderRepository();
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        User user = getCurrentUser(req);
        if (user == null) {
            redirect(req, resp, "/login");
            return;
        }
        
        String pathInfo = req.getPathInfo();
        if (pathInfo == null) pathInfo = "";
        
        if (pathInfo.equals("/detail")) {
            // Xem chi tiết order
            int orderId = parseInt(req.getParameter("id"), 0);
            orderRepo.findById(orderId).ifPresentOrElse(
                order -> {
                    // Kiểm tra quyền xem
                    if (order.getUserId() == user.getId() || user.isManager()) {
                        req.setAttribute("order", order);
                        try {
                            forward(req, resp, "order/detail.jsp");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        try {
                            redirect(req, resp, "/orders");
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                },
                () -> {
                    try {
                        redirect(req, resp, "/orders");
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            );
        } else {
            // Danh sách orders
            List<Order> orders = orderRepo.findByUserId(user.getId());
            req.setAttribute("orders", orders);
            forward(req, resp, "order/list.jsp");
        }
    }
}
