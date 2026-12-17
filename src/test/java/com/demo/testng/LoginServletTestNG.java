package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

public class LoginServletTestNG extends ServletTestSupport {
    @Test(groups = "smoke", description = "TC_NG_01 - Anonymous user gets the login form")
    public void showsLoginFormForAnonymousUser() throws Exception {
        when(request.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        new LoginServlet(mock(AuthService.class)).doGet(request, response);

        verify(dispatcher).forward(request, response);
        verifyNoInteractions(response);
    }

    @Test(groups = "smoke", description = "TC_NG_02 - Successful POST stores the user and redirects")
    public void logsInAndStartsSession() throws Exception {
        AuthService auth = mock(AuthService.class);
        User user = new User(1, "admin", "admin@clinic.vn", "Admin123", "ADMIN", true);
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Admin123");
        when(request.getSession(true)).thenReturn(session);
        when(request.getContextPath()).thenReturn("/clinic");
        when(auth.login("admin", "Admin123")).thenReturn(user);

        new LoginServlet(auth).doPost(request, response);

        verify(session).setAttribute("currentUser", user);
        verify(response).sendRedirect("/clinic/services");
    }

    @Test(groups = "regression", description = "TC_NG_03 - Invalid credentials show login error")
    public void invalidCredentialsDoNotStartSession() throws Exception {
        AuthService auth = mock(AuthService.class);
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Wrong123");
        when(request.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        new LoginServlet(auth).doPost(request, response);

        verify(auth).login("admin", "Wrong123");
        verify(request).setAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng");
        verify(dispatcher).forward(request, response);
        verify(request, never()).getSession(true);
    }

    @Test(groups = "regression", description = "TC_NG_04 - Locked account shows the lock error")
    public void lockedAccountReturnsToLoginForm() throws Exception {
        AuthService auth = mock(AuthService.class);
        when(request.getParameter("username")).thenReturn("locked");
        when(request.getParameter("password")).thenReturn("Locked123");
        when(request.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);
        when(auth.login("locked", "Locked123")).thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));

        new LoginServlet(auth).doPost(request, response);

        verify(request).setAttribute("error", "Tài khoản đã bị khóa");
        verify(dispatcher).forward(request, response);
        verify(request, never()).getSession(true);
    }
}
