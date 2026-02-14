package com.example.servlet;

import com.example.util.DatabaseConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

@WebServlet("/test-db")
public class DatabaseTestServlet extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        out.println("<html><head><title>DB Connection Test</title>");
        out.println("<style>");
        out.println("table { border-collapse: collapse; width: 50%; margin: 20px 0; }");
        out.println("th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }");
        out.println("th { background-color: #4CAF50; color: white; }");
        out.println(".success { color: green; }");
        out.println(".error { color: red; }");
        out.println("</style></head><body>");
        out.println("<h2>PostgreSQL Connection Test</h2>");
        
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            
            if (conn != null && !conn.isClosed()) {
                DatabaseMetaData metaData = conn.getMetaData();
                
                // Display connection info
                out.println("<div class='success'>");
                out.println("<h3>✅ Connection Successful!</h3>");
                out.println("<p><strong>Database URL:</strong> " + metaData.getURL() + "</p>");
                out.println("<p><strong>Database Product:</strong> " + metaData.getDatabaseProductName() + "</p>");
                out.println("</div>");
                
                // FIXED: "form" → "from"
                String sql = "SELECT * FROM student";
                stmt = conn.createStatement();
                rs = stmt.executeQuery(sql);
                
                out.println("<h3>Student Table Data:</h3>");
                out.println("<table>");
                out.println("<tr><th>ID</th><th>Name</th></tr>");
                
                while(rs.next()) {
                    // FIXED: JDBC uses 1-based indexing (not 0)
                    int id = rs.getInt(1);        // First column
                    String name = rs.getString(2); // Second column
                    
                    out.println("<tr>");
                    out.println("<td>" + id + "</td>");
                    out.println("<td>" + name + "</td>");
                    out.println("</tr>");
                }
                out.println("</table>");
                
            } else {
                out.println("<div class='error'><h3>❌ Connection Failed!</h3></div>");
            }
            
        } catch (SQLException e) {
            out.println("<div class='error'>");
            out.println("<h3>❌ SQL Error: " + e.getMessage() + "</h3>");
            out.println("<pre>");
            e.printStackTrace(out);
            out.println("</pre>");
            out.println("</div>");
        } finally {
            // FIXED: Properly close resources to prevent memory leaks
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                // Don't close connection here if using singleton pattern
                // DatabaseConnection.closeConnection(); 
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        
        out.println("</body></html>");
    }
}