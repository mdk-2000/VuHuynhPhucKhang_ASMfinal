package com.demo.testng;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;

import static org.mockito.Mockito.mock;

public abstract class ServletTestSupport {
    protected HttpServletRequest request;
    protected HttpServletResponse response;
    protected HttpSession session;
    protected RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void createHttpMocks() {
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
    }
}
