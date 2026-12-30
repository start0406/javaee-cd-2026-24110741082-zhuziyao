package com.campus.servlet;

import com.campus.dao.GoodsDao;
import com.campus.util.DBUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;

// 健康检查：部署后验证 Tomcat + 数据库是否就绪
public class HealthServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();

        boolean dbOk = false;
        int goods = 0;
        String err = "";
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            dbOk = conn != null;
            goods = new GoodsDao().countAll();
        } catch (Exception e) {
            err = e.getClass().getSimpleName() + ": " + e.getMessage();
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (Exception ignored) { }
            }
        }

        // 成功：{"status":"UP","db":"CONNECTED","dbOk":true,"goods":9,...}
        // 失败：{"status":"DOWN","db":"DISCONNECTED","dbOk":false,"goods":0,...,"error":"..."}
        // db 字段用语义化字符串 CONNECTED/DISCONNECTED，与接口清单响应示例一致；
        // 同时保留 dbOk 布尔与 goods/url/error 供程序化判断与排障
        out.print("{\"status\":\"" + (dbOk ? "UP" : "DOWN")
                + "\",\"db\":\"" + (dbOk ? "CONNECTED" : "DISCONNECTED") + "\""
                + ",\"dbOk\":" + dbOk
                + ",\"goods\":" + goods
                + ",\"url\":\"" + DBUtil.getUrl() + "\""
                + (err.isEmpty() ? "" : ",\"error\":\"" + err.replace("\"", "'") + "\"")
                + "}");
    }
}
