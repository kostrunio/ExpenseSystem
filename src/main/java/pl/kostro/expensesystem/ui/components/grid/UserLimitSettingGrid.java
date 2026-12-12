package pl.kostro.expensesystem.ui.components.grid;

import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Focusable;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.editor.EditorCloseListener;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.selection.SelectionListener;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.grid.editor.EditorOpenListener;
import com.vaadin.flow.component.grid.editor.EditorSaveListener;
import pl.kostro.expensesystem.ui.components.Amount;
import pl.kostro.expensesystem.AppCtxProvider;
import pl.kostro.expensesystem.model.entity.ExpenseSheetEntity;
import pl.kostro.expensesystem.model.entity.UserLimitEntity;
import pl.kostro.expensesystem.model.service.UserLimitService;
import pl.kostro.expensesystem.ui.views.settingsPage.AddUserDialog;
import pl.kostro.expensesystem.ui.views.settingsPage.SettingsChangeListener;
import pl.kostro.expensesystem.utils.msg.Msg;
import pl.kostro.expensesystem.utils.transform.service.ExpenseSheetTransformService;

import java.math.BigDecimal;
import java.text.MessageFormat;

public class UserLimitSettingGrid extends Grid<UserLimitEntity> implements SettingsChangeListener {
  
  private final ExpenseSheetTransformService eshts;
  private UserLimitService uls;
  private Button addUserLimitButton;
  private Button deleteUserLimitButton;

  private final TextField limitField = new TextField();
  private final TextField orderField = new TextField();
  private final TextField continuousField = new TextField();

  private final ExpenseSheetEntity expenseSheet;
  
  private final Binder<UserLimitEntity> binder = new Binder<>();

  private final SelectionListener<Grid<UserLimitEntity>, UserLimitEntity> itemSelected = event -> deleteUserLimitButton.setEnabled(!event.getAllSelectedItems().isEmpty());
  private final EditorOpenListener<UserLimitEntity> editorOpen = event -> binder.setBean(event.getItem());
  private final EditorCloseListener<UserLimitEntity> saveUserLimit = event -> {
    uls.merge(event.getItem());
    refreshValues();
  };
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> addUserClicked = event -> new AddUserDialog(UserLimitSettingGrid.this).open();
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> deleteUserClicked = event -> {
    ConfirmDialog dialog = new ConfirmDialog();
    dialog.setHeader(Msg.get("settingsPage.removeUserLabel"));
    dialog.setText(MessageFormat.format(Msg.get("settingsPage.removeUserQuestion"), getItem().getUser().getName()));
    dialog.setConfirmText(Msg.get("settingsPage.removeUserYes"));
    dialog.setConfirmButtonTheme("error primary");
    dialog.setCancelText(Msg.get("settingsPage.removeUserNo"));
    dialog.setCancelButtonTheme("primary");
    dialog.setCancelable(true);
    dialog.addConfirmListener(confirmEvent -> {
      ExpenseSheetEntity expenseSheet = VaadinSession.getCurrent().getAttribute(ExpenseSheetEntity.class);
      UserLimitEntity userLimit = getItem();
      expenseSheet.getUserLimitList().remove(userLimit);
      uls.remove(userLimit);
      refreshValues();
    });
    dialog.open();
  };

  public UserLimitSettingGrid() {
    eshts = AppCtxProvider.getBean(ExpenseSheetTransformService.class);
    uls = AppCtxProvider.getBean(UserLimitService.class);
    expenseSheet = VaadinSession.getCurrent().getAttribute(ExpenseSheetEntity.class);

    getEditor().setBinder(binder);
    Binder.Binding<UserLimitEntity, String> limitBinder = binder.forField(limitField)
        .bind(userLimit -> userLimit.getLimit().toString(), (userLimit, value) -> userLimit.setLimit(new BigDecimal(value.replaceAll(",", "."))));
    Binder.Binding<UserLimitEntity, String> orderBinder = binder.forField(orderField)
        .bind(userLimit -> userLimit.getOrder()+"", (userLimit, value) -> userLimit.setOrder(Integer.parseInt(value)));
    Binder.Binding<UserLimitEntity, String> continuousBinder = binder.forField(continuousField)
        .bind(userLimit -> userLimit.isContinuousSummary()+"", (userLimit, value) -> userLimit.setContinuousSummary(Boolean.parseBoolean(value)));
    
    addColumn(item -> item.getUser().getName())
      .setHeader(Msg.get("settingsPage.userName"));
    addColumn(item -> Amount.format(item.getLimit()))
      .setHeader(Msg.get("settingsPage.userLimit"))
      .setEditorComponent(limitField);
    addColumn(UserLimitEntity::getOrder)
      .setHeader(Msg.get("settingsPage.userOrder"))
      .setEditorComponent(orderField);
    addColumn(new ComponentRenderer<>(item -> item.isContinuousSummary() ? VaadinIcon.CHECK.create() : new Span()))
      .setHeader(Msg.get("settingsPage.userContinuous"))
      .setEditorComponent(continuousField);

    addSelectionListener(itemSelected);

    getEditor().addOpenListener(editorOpen);
    getEditor().addCloseListener(saveUserLimit);

    addItemDoubleClickListener(e -> {
      getEditor().editItem(e.getItem());
      Component editorComponent = e.getColumn().getEditorComponent();
      if (editorComponent instanceof Focusable) {
        ((Focusable) editorComponent).focus();
      }
    });
  }

  public void setAddUserLimitButton(Button button) {
    addUserLimitButton = button;
    addUserLimitButton.addClickListener(addUserClicked);
  }

  public void setDeleteUserLimitButton(Button button) {
    deleteUserLimitButton = button;
    deleteUserLimitButton.addClickListener(deleteUserClicked);
  }

  public void refreshValues() {
	  setItems(eshts.getUserLimitListNotRealUser(expenseSheet));
  }

  private UserLimitEntity getItem() {
	  return getSelectedItems().iterator().next();
  }
}
