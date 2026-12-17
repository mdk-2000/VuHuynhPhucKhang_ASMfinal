package com.demo.testng;

import com.demo.servlet.LogoutServlet;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

public class LogoutServletTestNG extends ServletTestSupport {
    @Test(groups = "regression", description = "TC_NG_07 - Logout invalidates the current session")
    public void logoutInvalidatesSession() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(request.getContextPath()).thenReturn("/clinic");

        new LogoutServlet().doGet(request, response);

        verify(session).invalidate();
        verify(response).sendRedirect("/clinic/login");
    }
}
