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
import pl.kostro.expensesystem.model.entity.CategoryEntity;
import pl.kostro.expensesystem.model.entity.ExpenseSheetEntity;
import pl.kostro.expensesystem.model.service.CategoryService;
import pl.kostro.expensesystem.model.service.ExpenseSheetService;
import pl.kostro.expensesystem.ui.notification.ShowNotification;
import pl.kostro.expensesystem.utils.msg.Msg;

@Slf4j
public class AddCategoryDialog extends Dialog {

  private ExpenseSheetService echs;
  private CategoryService cs;

  private final TextField nameField = new TextField(Msg.get("newCategory.label"));
  private SettingsChangeListener listener;

  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> cancelClicked = event -> close();
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> saveClicked = event -> {
    if (nameField.isEmpty()) {
      ShowNotification.fieldEmpty(nameField.getLabel());
      return;
    }
    ExpenseSheetEntity expenseSheet = VaadinSession.getCurrent().getAttribute(ExpenseSheetEntity.class);
    CategoryEntity category = new CategoryEntity(nameField.getValue(), expenseSheet.getCategoryList().size());
    cs.save(category);
	echs.addCategory(category, expenseSheet);
    listener.refreshValues();
    close();
  };

  public AddCategoryDialog(SettingsChangeListener listener) {
    echs = AppCtxProvider.getBean(ExpenseSheetService.class);
    cs = AppCtxProvider.getBean(CategoryService.class);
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

    Button cancel = new Button(Msg.get("newCategory.cancel"));
    cancel.addClickShortcut(Key.ESCAPE);
    cancel.addThemeVariants(ButtonVariant.PRIMARY);
    cancel.addClickListener(cancelClicked);

    Button save = new Button(Msg.get("newCategory.save"));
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
