package pl.kostro.expensesystem.ui.views.account;

import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.HasValue.ValueChangeListener;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.component.ComponentEventListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.kostro.expensesystem.AppCtxProvider;
import pl.kostro.expensesystem.model.entity.RealUserEntity;
import pl.kostro.expensesystem.model.service.RealUserService;
import pl.kostro.expensesystem.ui.notification.ShowNotification;
import pl.kostro.expensesystem.ui.views.main.MainView;
import pl.kostro.expensesystem.utils.msg.Msg;

@Route(value = "account", layout = MainView.class)
public class AccountView extends AccountDesign implements BeforeEnterObserver {

  private Logger logger = LogManager.getLogger();
  private RealUserService rus;
  private RealUserEntity loggedUser;

  private ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> saveEmailClicked = event -> {
    if (emailField.getValue().trim().equals(emailField2.getValue().trim())) {
      loggedUser.setEmail(emailField.getValue().trim());
      rus.merge(loggedUser, false);
      ShowNotification.changeEmailOK();
      emailField2.setValue("");
      emailField2.setEnabled(false);
      saveEmailButton.setEnabled(false);
    }
  };
  private ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> savePasswordClicked = event -> {
    if (newPasswordField.getValue().trim().equals(newPasswordField2.getValue().trim())) {
      loggedUser.setClearPassword(newPasswordField.getValue().trim());
      rus.merge(loggedUser, true);
      ShowNotification.changePasswordOK();
      oldPasswordField.setValue("");
      oldPasswordField.setEnabled(false);
      newPasswordField.setValue("");
      newPasswordField.setEnabled(false);
      newPasswordField2.setValue("");
      newPasswordField2.setEnabled(false);
      savePasswordButton.setEnabled(false);
    }
  };
  private ValueChangeListener<HasValue.ValueChangeEvent<String>> emailChanged = event -> emailField2.setEnabled(true);
  private ValueChangeListener<HasValue.ValueChangeEvent<String>> email2Changed = event -> saveEmailButton.setEnabled(emailField.getValue().trim().equals(emailField2.getValue().trim()));
  private ValueChangeListener<HasValue.ValueChangeEvent<String>> oldPasswordChanged = event -> {
    newPasswordField.setEnabled(oldPasswordField.getValue().trim().equals(loggedUser.getClearPassword()));
    newPasswordField2.setEnabled(oldPasswordField.getValue().trim().equals(loggedUser.getClearPassword()));
  };
  private ValueChangeListener<HasValue.ValueChangeEvent<String>> newPasswordChanged = event -> savePasswordButton.setEnabled(newPasswordField.getValue().trim().equals(newPasswordField2.getValue().trim()));
  private ValueChangeListener<HasValue.ValueChangeEvent<String>> newPassword2Changed = event -> savePasswordButton.setEnabled(newPasswordField.getValue().trim().equals(newPasswordField2.getValue().trim()));

  public AccountView() {
    rus = AppCtxProvider.getBean(RealUserService.class);
    setLabels();
    emailField.addValueChangeListener(emailChanged);
    emailField2.addValueChangeListener(email2Changed);
    saveEmailButton.addClickListener(saveEmailClicked);
    oldPasswordField.addValueChangeListener(oldPasswordChanged);
    newPasswordField.addValueChangeListener(newPasswordChanged);
    newPasswordField2.addValueChangeListener(newPassword2Changed);
    savePasswordButton.addClickListener(savePasswordClicked);
  }

  private void setLabels() {
    usernameField.setLabel(Msg.get("account.userName"));
    emailPanel.setTitle(Msg.get("account.emailPanel"));
    emailField.setLabel(Msg.get("account.emailField"));
    emailField2.setLabel(Msg.get("account.emailField2"));
    saveEmailButton.setText(Msg.get("account.saveEmailButton"));
    passwordPanel.setTitle(Msg.get("account.passwordPanel"));
    oldPasswordField.setLabel(Msg.get("account.oldPasswordField"));
    newPasswordField.setLabel(Msg.get("account.newPasswordField"));
    newPasswordField2.setLabel(Msg.get("account.newPasswordField2"));
    savePasswordButton.setText(Msg.get("account.savePasswordButton"));
  }

  @Override
  public void beforeEnter(BeforeEnterEvent event) {
    logger.info("Enter");
    loggedUser = VaadinSession.getCurrent().getAttribute(RealUserEntity.class);
    usernameField.setReadOnly(false);
    usernameField.setValue(loggedUser.getName());
    usernameField.setReadOnly(true);
    emailField.setValue(loggedUser.getEmail());
  }

  @Override
  protected void onAttach(AttachEvent event) {
    super.onAttach(event);
    MainView.getCurrent().setActiveView("account");
  }

}
