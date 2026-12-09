package pl.kostro.expensesystem.ui.components.form.login;

// import com.vaadin.event.ShortcutAction.KeyCode;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
// import com.vaadin.ui.themes.ValoTheme;

import pl.kostro.expensesystem.utils.msg.Msg;

@SuppressWarnings("serial")
public class LoginForm extends com.vaadin.flow.component.login.LoginForm {

  private Button loginButton;

  @Override
  public String getUsernameCaption() {
    return Msg.get("loginPage.userName");
  }

  @Override
  public String getPasswordCaption() {
    return Msg.get("loginPage.password");
  }

  @Override
  public String getLoginButtonCaption() {
    return Msg.get("loginPage.signIn");
  }

  @Override
  protected Component createContent(TextField userNameField, PasswordField passwordField, Button loginButton) {
    this.loginButton = loginButton;
    FormLayout loginForm = new FormLayout();

    userNameField.setWidth(15, Unit.EM);
    loginForm.add(userNameField);

    passwordField.setWidth(15, Unit.EM);
    loginForm.add(passwordField);

    Div buttons = new Div();
    buttons.setClassName("buttons");
    loginForm.add(buttons);

    loginButton.addStyleName(ValoTheme.BUTTON_FRIENDLY);
    loginButton.setClickShortcut(KeyCode.ENTER);
    loginButton.setDisableOnClick(true);
    buttons.add(loginButton);

    return loginForm;
  }

  public Button getLoginButton() {
    return loginButton;
  }
}
