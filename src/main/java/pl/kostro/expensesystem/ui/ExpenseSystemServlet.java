package pl.kostro.expensesystem.ui;
import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;

import com.vaadin.flow.spring.SpringServlet;

import pl.kostro.expensesystem.utils.mail.SendEmail;

@Component("vaadinServlet")
public class ExpenseSystemServlet extends SpringServlet {

  private static final long serialVersionUID = 3389588943611093398L;

    @Override
    protected final void servletInitialized() throws ServletException {
        super.servletInitialized();
        getService().addSessionInitListener(new ExpenseSystemSessionInitListener());
    }

    @Override
    protected void service(HttpServletRequest request,
        HttpServletResponse response) throws ServletException, IOException {
      try {
        super.service(request, response);
      } catch (Exception | Error e) {
        SendEmail.exception(e.getMessage(), e.getStackTrace());
        throw (e);
      }
    }
}