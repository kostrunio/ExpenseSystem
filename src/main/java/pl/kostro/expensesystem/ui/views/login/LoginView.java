package pl.kostro.expensesystem.ui.views.login;

import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.component.button.Button;
import lombok.extern.slf4j.Slf4j;
import pl.kostro.expensesystem.AppCtxProvider;
import pl.kostro.expensesystem.model.entity.RealUserEntity;
import pl.kostro.expensesystem.model.service.RealUserService;
import pl.kostro.expensesystem.ui.ExpenseSystemUI;
import pl.kostro.expensesystem.ui.notification.ShowNotification;
import pl.kostro.expensesystem.utils.msg.Msg;

@Slf4j
@Route("login")
public class LoginView extends LoginDesign {
  
  private RealUserService rus;

  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> signInClick = event -> {
    signInEnable();
    registerForm.setVisible(false);
    loginForm.setVisible(true);
  };
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> signUpClick = event -> {
    signUpEnable();
    loginForm.setVisible(false);
    registerForm.setVisible(true);
  };
  private final ComponentEventListener<com.vaadin.flow.component.login.AbstractLogin.LoginEvent> loginEvent = event -> {
    try {
      RealUserEntity loggedUser = rus.getUserData(event.getUsername(), event.getPassword());
      if (loggedUser == null) {
        ShowNotification.logonProblem();
//        loginForm.getLoginButton().setEnabled(true);
      } else {
        VaadinSession.getCurrent().setAttribute(RealUserEntity.class, loggedUser);
        ExpenseSystemUI.navigateAfterLogin();
      }
    } catch (Exception e) {
      e.printStackTrace();
      ShowNotification.dbProblem(e.getMessage());
//      loginForm.getLoginButton().setEnabled(true);
    }
  };

  public LoginView() {
    rus = AppCtxProvider.getBean(RealUserService.class);
    log.info("create");
    setLabels();
    signIn.setDisableOnClick(true);
    signUp.setDisableOnClick(true);

    signIn.setThemeVariants(ButtonVariant.LUMO_TERTIARY);
    signUp.setThemeVariants(ButtonVariant.LUMO_TERTIARY);
    signIn.addClickListener(signInClick);
    signUp.addClickListener(signUpClick);
    
    loginForm.addLoginListener(loginEvent);
  }

  private void setLabels() {
    signIn.setText(Msg.get("loginPage.signin"));
    signUp.setText(Msg.get("loginPage.signup"));
    loginInfoText.getElement().setProperty("innerHTML", Msg.get("loginPage.welcome"));
  }

  private void signInEnable() {
    signIn.setThemeVariants(ButtonVariant.LUMO_PRIMARY);

    signUp.setEnabled(true);
    signUp.removeThemeVariants(ButtonVariant.LUMO_PRIMARY);
  }

  private void signUpEnable() {
    signUp.setThemeVariants(ButtonVariant.LUMO_PRIMARY);

    signIn.setEnabled(true);
    signIn.removeThemeVariants(ButtonVariant.LUMO_PRIMARY);
  }
}
