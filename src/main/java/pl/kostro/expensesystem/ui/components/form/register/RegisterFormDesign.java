package pl.kostro.expensesystem.ui.components.form.register;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;

public class RegisterFormDesign extends FormLayout {
  protected TextField nameField = new TextField();
  protected PasswordField passwordField = new PasswordField();
  protected PasswordField rePasswordField = new PasswordField();
  protected TextField emailField = new TextField();
  protected Button saveButton = new Button();

  public RegisterFormDesign() {
    setResponsiveSteps(new ResponsiveStep("0", 1));
    nameField.setRequiredIndicatorVisible(true);
    nameField.setWidthFull();
    passwordField.setRequiredIndicatorVisible(true);
    passwordField.setWidthFull();
    rePasswordField.setRequiredIndicatorVisible(true);
    rePasswordField.setWidthFull();
    emailField.setRequiredIndicatorVisible(true);
    emailField.setWidthFull();
    add(nameField, passwordField, rePasswordField, emailField, createButtons());
  }

  private Component createButtons() {
    Div layout = new Div();
    layout.setClassName("buttons");
    saveButton.setClassName("friendly");
    saveButton.setThemeName("primary");
    layout.add(saveButton);
    return layout;
  }
}
