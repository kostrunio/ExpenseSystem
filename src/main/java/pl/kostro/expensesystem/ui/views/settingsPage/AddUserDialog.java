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
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import lombok.extern.slf4j.Slf4j;
import pl.kostro.expensesystem.AppCtxProvider;
import pl.kostro.expensesystem.model.entity.ExpenseSheetEntity;
import pl.kostro.expensesystem.model.entity.UserLimitEntity;
import pl.kostro.expensesystem.model.service.ExpenseSheetService;
import pl.kostro.expensesystem.model.service.UserLimitService;
import pl.kostro.expensesystem.model.service.UserService;
import pl.kostro.expensesystem.ui.notification.ShowNotification;
import pl.kostro.expensesystem.utils.msg.Msg;

@Slf4j
public class AddUserDialog extends Dialog {

  private UserLimitService uls;
  private UserService us;
  private ExpenseSheetService eshs;

  private final TextField nameField = new TextField(Msg.get("newUser.label"));
  private SettingsChangeListener listener;

  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> cancelClicked = event -> close();
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> saveClicked = event -> {
    if (nameField.isEmpty()) {
      ShowNotification.fieldEmpty(nameField.getLabel());
      return;
    }
    ExpenseSheetEntity expenseSheet = VaadinSession.getCurrent().getAttribute(ExpenseSheetEntity.class);
    UserLimitEntity userLimit = uls.create(us.createAndSave(nameField.getValue()), expenseSheet.getUserLimitList().size());
    expenseSheet.getUserLimitList().add(userLimit);
    eshs.merge(expenseSheet);
    listener.refreshValues();
    close();
  };

  public AddUserDialog(SettingsChangeListener listener) {
    uls = AppCtxProvider.getBean(UserLimitService.class);
    us = AppCtxProvider.getBean(UserService.class);
    eshs = AppCtxProvider.getBean(ExpenseSheetService.class);
    log.info("show");
    this.listener = listener;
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
    result.add(nameField);
    result.add(buildFooter());

    return result;
  }

  private Component buildFooter() {
    HorizontalLayout footer = new HorizontalLayout();
    footer.setMargin(false);
//    footer.addClassName(ValoTheme.WINDOW_BOTTOM_TOOLBAR);
    footer.setWidth(100.0f, Unit.PERCENTAGE);

    Button cancel = new Button(Msg.get("newUser.cancel"));
    cancel.addClickShortcut(Key.ESCAPE);
    cancel.addThemeVariants(ButtonVariant.PRIMARY);
    cancel.addClickListener(cancelClicked);

    Button save = new Button(Msg.get("newUser.save"));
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
