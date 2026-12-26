package com.example;

import java.io.IOException;
import javax.annotation.PostConstruct;
import javax.naming.InitialContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.sql.DataSource;

/** 2015 年ごろに作られた、という想定の Servlet */
public class OrderServlet extends HttpServlet {
    private DataSource dataSource;

    @PostConstruct
    public void setUp() throws Exception {
        dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/orders");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Object error = request.getAttribute("javax.servlet.error.exception");
        response.getWriter().println(error == null ? "orders" : "error");
    }
}
