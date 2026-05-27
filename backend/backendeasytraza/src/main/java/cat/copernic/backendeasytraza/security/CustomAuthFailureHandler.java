package cat.copernic.backendeasytraza.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import java.io.IOException;

public class CustomAuthFailureHandler implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception)
            throws IOException, ServletException {

        if (exception instanceof InternalAuthenticationServiceException &&
            exception.getCause() != null &&
            exception.getCause().getMessage().contains("Communications link failure")) {

            response.sendRedirect("/login?dbError");
            return;
        }

        response.sendRedirect("/login?error");
    }
}
