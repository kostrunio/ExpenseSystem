package pl.kostro.expensesystem.ui.views.account;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.card.Card;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

public class AccountDesign extends VerticalLayout {
  protected Span titleLabel = new Span("Ustawienia konta");
  protected TextField usernameField = new TextField();
  protected Card emailPanel = new Card();
  protected TextField emailField = new TextField();
  protected TextField emailField2 = new TextField();
  protected Button saveEmailButton = new Button();
  protected Card passwordPanel = new Card();
  protected PasswordField oldPasswordField = new PasswordField();
  protected PasswordField newPasswordField = new PasswordField();
  protected PasswordField newPasswordField2 = new PasswordField();
  protected Button savePasswordButton = new Button();

  public AccountDesign() {
    setClassName("account-layout");
    titleLabel.addClassName("h1");
    titleLabel.addClassName("no-margin");
    titleLabel.addClassName("colored");
    usernameField.setEnabled(false);
    usernameField.setClassName("username-field");
    usernameField.setWidthFull();
    usernameField.setReadOnly(true);
    add(titleLabel, usernameField, createPanelsLayout());
  }

  private Component createPanelsLayout() {
    Div layout = new Div();
    layout.setWidthFull();
    layout.add(createEmailPanel(), createPasswordPanel());
    return layout;
  }

  private Component createEmailPanel() {
    emailPanel.setTitle("Adres e-mail");
    emailPanel.addClassName("email-panel");
    VerticalLayout layout = new VerticalLayout();
    emailField.setWidthFull();
    emailField2.setEnabled(false);
    emailField2.setWidthFull();
    emailField2.setTooltipText("W celu zmiany adresu, wpisz nowy powyżej i tutaj.");
    emailField2.setPlaceholder("W celu zmiany adresu, wpisz nowy powyżej i tutaj.");
    saveEmailButton.setEnabled(false);
    saveEmailButton.setClassName("friendly");
    saveEmailButton.addThemeVariants(ButtonVariant.PRIMARY);
    saveEmailButton.setWidthFull();
    layout.add(emailField, emailField2, saveEmailButton);
    layout.setHorizontalComponentAlignment(Alignment.START, saveEmailButton);
    emailPanel.add(layout);
    return emailPanel;
  }

  private Component createPasswordPanel() {
    passwordPanel.setTitle("Hasło");
    passwordPanel.addClassName("password-panel");
    VerticalLayout layout = new VerticalLayout();
    oldPasswordField.setWidthFull();
    newPasswordField.setEnabled(false);
    newPasswordField.setWidthFull();
    newPasswordField2.setEnabled(false);
    newPasswordField2.setWidthFull();
    savePasswordButton.setEnabled(false);
    savePasswordButton.setClassName("friendly");
    savePasswordButton.addThemeVariants(ButtonVariant.PRIMARY);
    savePasswordButton.setWidthFull();
    layout.add(oldPasswordField, newPasswordField, newPasswordField2, savePasswordButton);
    layout.setHorizontalComponentAlignment(Alignment.START, savePasswordButton);
    passwordPanel.add(layout);
    return passwordPanel;
  }
}
