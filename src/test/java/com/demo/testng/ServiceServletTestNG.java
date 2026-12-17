package com.demo.testng;

import com.demo.model.MedicalService;
import com.demo.model.User;
import com.demo.service.ClinicService;
import com.demo.servlet.ServiceServlet;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;

import static org.mockito.Mockito.*;

public class ServiceServletTestNG extends ServletTestSupport {
    @Test(groups = "smoke", description = "TC_NG_08 - Authenticated GET lists services")
    public void listsServicesForAuthenticatedUser() throws Exception {
        ClinicService clinic = mock(ClinicService.class);
        List<MedicalService> services = List.of(
                new MedicalService(1, "DV-001", "Khám QA", 250_000, 30, "Nội khoa"));
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(new User());
        when(request.getRequestDispatcher("/WEB-INF/views/services.jsp")).thenReturn(dispatcher);
        when(clinic.findAll()).thenReturn(services);

        new ServiceServlet(clinic).doGet(request, response);

        verify(request).setAttribute("services", services);
        verify(dispatcher).forward(request, response);
        verify(clinic, never()).search(anyString());
    }

    @Test(groups = "regression", description = "TC_NG_09 - Anonymous GET redirects to login")
    public void blocksAnonymousRead() throws Exception {
        ClinicService clinic = mock(ClinicService.class);
        when(request.getContextPath()).thenReturn("/clinic");

        new ServiceServlet(clinic).doGet(request, response);

        verify(response).sendRedirect("/clinic/login");
        verifyNoInteractions(clinic);
    }

    @Test(groups = "regression", description = "TC_NG_10 - Anonymous POST must stop at login")
    public void blocksAnonymousWrite() throws Exception {
        ClinicService clinic = mock(ClinicService.class);
        when(request.getContextPath()).thenReturn("/clinic");
        when(request.getRequestDispatcher("/WEB-INF/views/services.jsp")).thenReturn(dispatcher);

        new ServiceServlet(clinic).doPost(request, response);

        SoftAssert checks = new SoftAssert();
        checks.assertTrue(mockingDetails(response).getInvocations().stream().anyMatch(invocation ->
                        invocation.getMethod().getName().equals("sendRedirect")
                                && "/clinic/login".equals(invocation.getArgument(0))),
                "Must redirect to /clinic/login");
        checks.assertTrue(mockingDetails(clinic).getInvocations().isEmpty(),
                "Must stop before calling ClinicService");
        checks.assertAll("BUG-02: anonymous POST must be rejected by the authentication guard");
    }
}
