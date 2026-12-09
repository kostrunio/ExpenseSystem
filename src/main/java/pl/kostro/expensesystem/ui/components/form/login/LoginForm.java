package pl.kostro.expensesystem.ui.components.form.login;

import com.vaadin.flow.component.login.LoginI18n;

import pl.kostro.expensesystem.utils.msg.Msg;

public class LoginForm extends com.vaadin.flow.component.login.LoginForm {

  public LoginForm() {
    setForgotPasswordButtonVisible(false);
    LoginI18n i18n = new LoginI18n();
    LoginI18n.Form i18nForm = new LoginI18n.Form();
    i18nForm.setTitle("");
    i18nForm.setUsername(Msg.get("loginPage.userName"));
    i18nForm.setPassword(Msg.get("loginPage.password"));
    i18nForm.setSubmit(Msg.get("loginPage.signIn"));
    i18n.setForm(i18nForm);
    setI18n(i18n);
  }

}
