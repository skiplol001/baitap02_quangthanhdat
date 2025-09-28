package controller;

import dao.UserDAO;
import model.User;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/users")
public class UserServlet extends HttpServlet {
    private UserDAO userDAO;

    public void init() {
        userDAO = new UserDAO();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        String action = request.getParameter("action");
        
        if (action == null) {
            action = "list";
        }
        
        try {
            switch (action) {
                case "form":
                    showForm(response);
                    break;
                case "edit":
                    showEditForm(request, response);
                    break;
                case "delete":
                    deleteUser(request, response);
                    break;
                case "list":
                default:
                    listUsers(response);
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        String action = request.getParameter("action");
        
        try {
            switch (action) {
                case "insert":
                    insertUser(request, response);
                    break;
                case "update":
                    updateUser(request, response);
                    break;
                default:
                    listUsers(response);
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void listUsers(HttpServletResponse response) throws IOException {
        PrintWriter out = response.getWriter();
        List<User> users = userDAO.selectAllUsers();
        
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>Danh sách Users</title>");
        out.println("<meta charset='UTF-8'>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h1>Danh sách Users</h1>");
        out.println("<a href='?action=form'>Thêm User mới</a>");
        out.println("<br><br>");
        
        if (users.isEmpty()) {
            out.println("<p>Không có user nào</p>");
        } else {
            out.println("<table border='1' cellpadding='8' cellspacing='0'>");
            out.println("<tr>");
            out.println("<th>ID</th>");
            out.println("<th>Name</th>");
            out.println("<th>Email</th>");
            out.println("<th>Country</th>");
            out.println("<th>Actions</th>");
            out.println("</tr>");
            
            for (User user : users) {
                out.println("<tr>");
                out.println("<td>" + user.getId() + "</td>");
                out.println("<td>" + user.getName() + "</td>");
                out.println("<td>" + user.getEmail() + "</td>");
                out.println("<td>" + user.getCountry() + "</td>");
                out.println("<td>");
                out.println("<a href='?action=edit&id=" + user.getId() + "'>Sửa</a> | ");
                out.println("<a href='?action=delete&id=" + user.getId() + "' onclick='return confirm(\"Bạn có chắc muốn xóa?\")'>Xóa</a>");
                out.println("</td>");
                out.println("</tr>");
            }
            
            out.println("</table>");
        }
        
        out.println("<br>");
        out.println("<a href='index.html'>Quay lại trang chủ</a>");
        out.println("</body>");
        out.println("</html>");
    }

    private void showForm(HttpServletResponse response) throws IOException {
        PrintWriter out = response.getWriter();
        
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>Thêm User</title>");
        out.println("<meta charset='UTF-8'>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h1>Thêm User mới</h1>");
        out.println("<form method='post' action='?action=insert'>");
        out.println("Name: <input type='text' name='name' required><br><br>");
        out.println("Password: <input type='password' name='password' required><br><br>");
        out.println("Email: <input type='email' name='email' required><br><br>");
        out.println("Country: <input type='text' name='country' required><br><br>");
        out.println("<input type='submit' value='Thêm'>");
        out.println("</form>");
        out.println("<br>");
        out.println("<a href='?action=list'>Quay lại danh sách</a>");
        out.println("</body>");
        out.println("</html>");
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        User user = userDAO.selectUser(id);
        PrintWriter out = response.getWriter();
        
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>Sửa User</title>");
        out.println("<meta charset='UTF-8'>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h1>Sửa User</h1>");
        out.println("<form method='post' action='?action=update'>");
        out.println("<input type='hidden' name='id' value='" + user.getId() + "'>");
        out.println("Name: <input type='text' name='name' value='" + user.getName() + "' required><br><br>");
        out.println("Password: <input type='password' name='password' value='" + user.getPassword() + "' required><br><br>");
        out.println("Email: <input type='email' name='email' value='" + user.getEmail() + "' required><br><br>");
        out.println("Country: <input type='text' name='country' value='" + user.getCountry() + "' required><br><br>");
        out.println("<input type='submit' value='Cập nhật'>");
        out.println("</form>");
        out.println("<br>");
        out.println("<a href='?action=list'>Quay lại danh sách</a>");
        out.println("</body>");
        out.println("</html>");
    }

    private void insertUser(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String name = request.getParameter("name");
        String password = request.getParameter("password");
        String email = request.getParameter("email");
        String country = request.getParameter("country");
        
        User newUser = new User(name, password, email, country);
        userDAO.insertUser(newUser);
        
        response.sendRedirect("?action=list");
    }

    private void updateUser(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        String name = request.getParameter("name");
        String password = request.getParameter("password");
        String email = request.getParameter("email");
        String country = request.getParameter("country");
        
        User user = new User(id, name, password, email, country);
        userDAO.updateUser(user);
        
        response.sendRedirect("?action=list");
    }

    private void deleteUser(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        userDAO.deleteUser(id);
        response.sendRedirect("?action=list");
    }
}