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

  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> signInClicked = event -> {
    signInEnable();
    registerForm.setVisible(false);
    loginForm.setVisible(true);
  };
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> signUpClicked = event -> {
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
    signIn.addClickListener(signInClicked);
    signUp.addClickListener(signUpClicked);
    
    loginForm.addLoginListener(loginEvent);
  }

  private void setLabels() {
    signIn.setText(Msg.get("loginPage.signin"));
    signUp.setText(Msg.get("loginPage.signup"));
    loginInfoText.getElement().setProperty("innerHTML", Msg.get("loginPage.welcome"));
  }

  private void signInEnable() {
    signIn.removeClassName("borderless");
    signIn.addClassName("borderless-colored");

    signUp.setEnabled(true);
    signUp.removeClassNames("borderless-colored");
    signUp.addClassName("borderless");
  }

  private void signUpEnable() {
    signUp.removeClassName("borderless");
    signUp.addClassName("borderless-colored");

    signIn.setEnabled(true);
    signIn.removeClassNames("borderless-colored");
    signIn.addClassNames("borderless");
  }
}
