package pl.kostro.expensesystem.ui.views.login;

import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import pl.kostro.expensesystem.ui.components.form.login.LoginForm;
import pl.kostro.expensesystem.ui.components.form.register.RegisterForm;

public class LoginDesign extends Div {
  protected VerticalLayout centeringLayout = new VerticalLayout();
  protected VerticalLayout loginPanel = new VerticalLayout();
  protected HorizontalLayout buttons = new HorizontalLayout();
  protected Button signIn = new Button();
  protected Button signUp = new Button();
  protected LoginForm loginForm = new LoginForm();
  protected RegisterForm registerForm = new RegisterForm();
  protected Div loginInformation = new Div();
  protected Span loginInfoText = new Span();

  public LoginDesign() {
    setClassName("login-screen");
    setWidth("100%");
    add(createCenteringLayout(), createLoginInformation());
  }

  private Component createCenteringLayout() {
    centeringLayout.addClassName("centering-layout");
    centeringLayout.setSpacing(false);
    centeringLayout.setSizeUndefined();
    centeringLayout.setMargin(false);
    centeringLayout.add(createLoginPanel());
    centeringLayout.setHorizontalComponentAlignment(Alignment.CENTER, loginPanel);
    return centeringLayout;
  }

  private Component createLoginPanel() {
    loginPanel.setClassName("login-panel");
    loginPanel.setSpacing(false);
    loginPanel.setSizeUndefined();
    loginPanel.setMargin(false);
    loginForm.setClassName("login-form");
    registerForm.setVisible(false);
    registerForm.setClassName("login-form");
    loginPanel.add(createButtons(), loginForm, registerForm);
    loginPanel.setHorizontalComponentAlignment(Alignment.CENTER, buttons);
    loginPanel.setHorizontalComponentAlignment(Alignment.CENTER, loginForm);
    loginPanel.setHorizontalComponentAlignment(Alignment.CENTER, registerForm);
    return loginPanel;
  }

  private Component createButtons() {
    buttons.setSpacing(false);
    buttons.setWidth("100%");
    signIn.setEnabled(false);
    signIn.setClassName("borderless-colored");
    signIn.setWidth("100%");
    signUp.setClassName("borderless");
    signUp.setWidth("100%");
    buttons.add(signIn, signUp);
    buttons.setVerticalComponentAlignment(Alignment.CENTER, signUp);
    return buttons;
  }

  private Component createLoginInformation() {
    loginInformation.setClassName("login-information");
    loginInfoText.setWidth("100%");
    loginInformation.add(loginInfoText);
    return loginInformation;
  }
}
