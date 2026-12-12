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
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import lombok.extern.slf4j.Slf4j;
import pl.kostro.expensesystem.model.entity.ExpenseSheetEntity;
import pl.kostro.expensesystem.ui.notification.ShowNotification;
import pl.kostro.expensesystem.utils.msg.Msg;

@Slf4j
public class ExpenseSheetEditPasswordDialog extends Dialog {

  private final PasswordField oldPasswordField = new PasswordField(Msg.get("expenseSheet.oldPassword"));
  private final PasswordField newPasswordField = new PasswordField(Msg.get("expenseSheet.newPassword"));
  private final PasswordField reNewPasswordField = new PasswordField(Msg.get("expenseSheet.reNewPassword"));
  private ExpenseSheetPasswordChangeListener listener;

  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> cancelClicked = event -> close();
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> saveClicked = event -> {
    ExpenseSheetEntity expenseSheet = VaadinSession.getCurrent().getAttribute(ExpenseSheetEntity.class);
    if (oldPasswordField.getValue().isEmpty()) {
      ShowNotification.fieldEmpty(oldPasswordField.getLabel());
      return;
    }
    if (newPasswordField.getValue().isEmpty()) {
      ShowNotification.fieldEmpty(newPasswordField.getLabel());
      return;
    }
    if (reNewPasswordField.getValue().isEmpty()) {
      ShowNotification.fieldEmpty(reNewPasswordField.getLabel());
      return;
    }
    if (!oldPasswordField.getValue().equals(expenseSheet.getKey())
        || !newPasswordField.getValue().equals(reNewPasswordField.getValue())) {
      ShowNotification.passwordProblem();
      return;
    }
    listener.expenseSheetPasswordChanged(newPasswordField.getValue());
    close();
  };

  public ExpenseSheetEditPasswordDialog(ExpenseSheetPasswordChangeListener listener) {
    log.info("show");
    this.listener = listener;
    setHeaderTitle(Msg.get("expenseSheet.edit"));
    setModality(ModalityMode.STRICT);
    setCloseOnEsc(false);
    setCloseOnOutsideClick(false);
    setResizable(false);
    setWidth(300.0f, Unit.PIXELS);

    add(buildContent());
  }

  private Component buildContent() {
    VerticalLayout result = new VerticalLayout();

    oldPasswordField.focus();
    
    oldPasswordField.setWidthFull();
    newPasswordField.setWidthFull();
    reNewPasswordField.setWidthFull();
    result.add(oldPasswordField, newPasswordField, reNewPasswordField);
    result.add(buildFooter());

    return result;
  }

  private Component buildFooter() {
    HorizontalLayout footer = new HorizontalLayout();
    footer.setMargin(false);
//    footer.addClassName(ValoTheme.WINDOW_BOTTOM_TOOLBAR);
    footer.setWidth(100.0f, Unit.PERCENTAGE);

    Button cancel = new Button(Msg.get("expenseSheet.cancel"));
    cancel.addClickShortcut(Key.ESCAPE);
    cancel.addThemeVariants(ButtonVariant.PRIMARY);
    cancel.addClickListener(cancelClicked);

    Button save = new Button(Msg.get("expenseSheet.save"));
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
