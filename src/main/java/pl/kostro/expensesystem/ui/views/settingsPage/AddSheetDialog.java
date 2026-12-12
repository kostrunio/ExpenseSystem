package pl.kostro.expensesystem.ui.views.settingsPage;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.ModalityMode;
import com.vaadin.flow.component.Unit;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import lombok.extern.slf4j.Slf4j;
import pl.kostro.expensesystem.AppCtxProvider;
import pl.kostro.expensesystem.model.entity.ExpenseSheetEntity;
import pl.kostro.expensesystem.model.entity.RealUserEntity;
import pl.kostro.expensesystem.model.entity.UserLimitEntity;
import pl.kostro.expensesystem.model.service.ExpenseSheetService;
import pl.kostro.expensesystem.model.service.RealUserService;
import pl.kostro.expensesystem.model.service.UserLimitService;
import pl.kostro.expensesystem.ui.views.main.MainView;
import pl.kostro.expensesystem.ui.notification.ShowNotification;
import pl.kostro.expensesystem.utils.msg.Msg;

@Slf4j
public class AddSheetDialog extends Dialog {

  private ExpenseSheetService eshs;
  private UserLimitService uls;
  private RealUserService rus;

  private final TextField nameField = new TextField(Msg.get("newSheet.label"));
  private final PasswordField passwordField = new PasswordField(Msg.get("newSheet.password"));
  private final PasswordField rePasswordField = new PasswordField(Msg.get("newSheet.repassword"));

  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> cancelClicked = event -> close();
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> saveClicked = event -> {
    if (nameField.isEmpty()) {
      ShowNotification.fieldEmpty(nameField.getLabel());
      return;
    }
    if (passwordField.getValue().isEmpty()
        || rePasswordField.getValue().isEmpty()
        || !passwordField.getValue().equals(rePasswordField.getValue())) {
      ShowNotification.passwordProblem();
      return;
    }
    RealUserEntity loggedUser = VaadinSession.getCurrent().getAttribute(RealUserEntity.class);
    UserLimitEntity userLimit = uls.create(loggedUser, 0);
    ExpenseSheetEntity expenseSheet = eshs.create(nameField.getValue(), passwordField.getValue(), loggedUser, userLimit);
    loggedUser.getExpenseSheetList().add(expenseSheet);
    rus.merge(loggedUser, false);
    if (loggedUser.getDefaultExpenseSheet() == null)
      rus.setDefaultExpenseSheet(loggedUser, expenseSheet);
    VaadinSession.getCurrent().setAttribute(ExpenseSheetEntity.class, expenseSheet);
    MainView.getCurrent().refresh();
    close();
  };

  public AddSheetDialog() {
    eshs = AppCtxProvider.getBean(ExpenseSheetService.class);
    uls = AppCtxProvider.getBean(UserLimitService.class);
    rus = AppCtxProvider.getBean(RealUserService.class);
    log.info("show");
    setModality(ModalityMode.STRICT);
    setCloseOnEsc(false);
    setCloseOnOutsideClick(false);
    setResizable(false);
    setWidth(300.0f, Unit.PIXELS);

    add(buildContent());
  }

  private Component buildContent() {
    VerticalLayout result = new VerticalLayout();

    nameField.focus();
    
    nameField.setWidthFull();
    passwordField.setWidthFull();
    rePasswordField.setWidthFull();
    result.add(nameField, passwordField, rePasswordField);
    result.add(buildFooter());

    return result;
  }

  private Component buildFooter() {
    HorizontalLayout footer = new HorizontalLayout();
    footer.setMargin(false);
//    footer.addClassName(ValoTheme.WINDOW_BOTTOM_TOOLBAR);
    footer.setWidth(100.0f, Unit.PERCENTAGE);

    Button cancel = new Button(Msg.get("newSheet.cancel"));
    cancel.addClickShortcut(Key.ESCAPE);
    cancel.addThemeVariants(ButtonVariant.PRIMARY);
    cancel.addClickListener(cancelClicked);

    Button save = new Button(Msg.get("newSheet.save"));
    save.addClassName("friendly");
    save.addThemeVariants(ButtonVariant.PRIMARY);
    save.addClickShortcut(Key.ENTER);
    save.addClickListener(saveClicked);

    footer.add(cancel, save);
    footer.setFlexGrow(1, save);
    footer.setVerticalComponentAlignment(Alignment.START, cancel);
    return footer;
  }

}
