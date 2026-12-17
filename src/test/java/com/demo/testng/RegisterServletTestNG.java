package com.demo.testng;

import com.demo.service.AuthService;
import com.demo.servlet.RegisterServlet;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

public class RegisterServletTestNG extends ServletTestSupport {
    @Test(groups = "smoke", description = "TC_NG_05 - Valid registration redirects to login")
    public void validRegistrationRedirectsToLogin() throws Exception {
        AuthService auth = mock(AuthService.class);
        givenRegistration("Pass1234");

        new RegisterServlet(auth).doPost(request, response);

        verify(auth).register("qa_new", "qa@example.test", "Pass1234", "Pass1234");
        verify(response).sendRedirect("/clinic/login?registered=true");
    }

    @Test(groups = "regression", description = "TC_NG_06 - Invalid confirmation returns the registration form")
    public void invalidRegistrationShowsError() throws Exception {
        AuthService auth = mock(AuthService.class);
        givenRegistration("Other1234");
        when(request.getRequestDispatcher("/WEB-INF/views/register.jsp")).thenReturn(dispatcher);
        when(auth.register("qa_new", "qa@example.test", "Pass1234", "Other1234"))
                .thenThrow(new IllegalArgumentException("Xác nhận mật khẩu không khớp"));

        new RegisterServlet(auth).doPost(request, response);

        verify(request).setAttribute("error", "Xác nhận mật khẩu không khớp");
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    private void givenRegistration(String confirmation) {
        when(request.getContextPath()).thenReturn("/clinic");
        when(request.getParameter("username")).thenReturn("qa_new");
        when(request.getParameter("email")).thenReturn("qa@example.test");
        when(request.getParameter("password")).thenReturn("Pass1234");
        when(request.getParameter("confirmPassword")).thenReturn(confirmation);
    }
}
