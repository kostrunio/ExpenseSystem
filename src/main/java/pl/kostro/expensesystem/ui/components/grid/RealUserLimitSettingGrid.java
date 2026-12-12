package pl.kostro.expensesystem.ui.components.grid;

import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Focusable;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.editor.EditorCloseListener;
import com.vaadin.flow.component.grid.editor.EditorSaveListener;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.selection.SelectionListener;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.grid.editor.EditorOpenListener;
import pl.kostro.expensesystem.ui.components.Amount;
import pl.kostro.expensesystem.AppCtxProvider;
import pl.kostro.expensesystem.model.entity.ExpenseSheetEntity;
import pl.kostro.expensesystem.model.entity.UserLimitEntity;
import pl.kostro.expensesystem.model.service.UserLimitService;
import pl.kostro.expensesystem.ui.notification.ShowNotification;
import pl.kostro.expensesystem.ui.views.settingsPage.AddRealUserDialog;
import pl.kostro.expensesystem.ui.views.settingsPage.SettingsChangeListener;
import pl.kostro.expensesystem.utils.msg.Msg;
import pl.kostro.expensesystem.utils.transform.service.ExpenseSheetTransformService;

import java.math.BigDecimal;
import java.text.MessageFormat;

public class RealUserLimitSettingGrid extends Grid<UserLimitEntity> implements SettingsChangeListener {

  private final ExpenseSheetTransformService eshts;
  private UserLimitService uls;
  private Button addUserLimitButton;
  private Button deleteUserLimitButton;

  private ExpenseSheetEntity expenseSheet;
  
  private final Binder<UserLimitEntity> binder = new Binder<>();

  private final SelectionListener<Grid<UserLimitEntity>, UserLimitEntity> itemSelected = event -> deleteUserLimitButton.setEnabled(!event.getAllSelectedItems().isEmpty());
  private final EditorOpenListener<UserLimitEntity> editorOpen = event -> binder.setBean(event.getItem());
  private final EditorCloseListener<UserLimitEntity> saveRealUserLimit = event -> {
    uls.merge(event.getItem());
    refreshValues();
  };
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> addUserClicked = event -> new AddRealUserDialog(RealUserLimitSettingGrid.this).open();
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> deleteUserClicked = event -> {
    ConfirmDialog dialog = new ConfirmDialog();
    dialog.setHeader(Msg.get("settingsPage.removeRealUserLabel"));
    dialog.setText(MessageFormat.format(Msg.get("settingsPage.removeRealUserQuestion"), getItem().getUser().getName()));
    dialog.setConfirmText(Msg.get("settingsPage.removeRealUserYes"));
    dialog.setConfirmButtonTheme("error primary");
    dialog.setCancelText(Msg.get("settingsPage.removeRealUserNo"));
    dialog.setCancelButtonTheme("primary");
    dialog.setCancelable(true);
    dialog.addConfirmListener(confirmEvent -> {
      if (expenseSheet.getOwner().equals(getItem().getUser())) {
        ShowNotification.removeOwnerProblem();
        return;
      }
      UserLimitEntity userLimit = getItem();
      expenseSheet.getUserLimitList().remove(userLimit);
      uls.remove(userLimit);
      refreshValues();
    });
    dialog.open();
  };

  public RealUserLimitSettingGrid() {
    eshts = AppCtxProvider.getBean(ExpenseSheetTransformService.class);
    uls = AppCtxProvider.getBean(UserLimitService.class);
    expenseSheet = VaadinSession.getCurrent().getAttribute(ExpenseSheetEntity.class);

    TextField limitField = new TextField();
    TextField orderField = new TextField();
    TextField continuousField = new TextField();

    getEditor().setBinder(binder);
    binder.forField(limitField)
        .bind(userLimit -> userLimit.getLimit().toString(), (userLimit, value) -> userLimit.setLimit(new BigDecimal(value.replaceAll(",", "."))));
    binder.forField(orderField)
        .bind(userLimit -> userLimit.getOrder()+"", (userLimit, value) -> userLimit.setOrder(Integer.parseInt(value)));
    binder.forField(continuousField)
            .bind(userLimit -> userLimit.isContinuousSummary()+"", (userLimit, value) -> userLimit.setContinuousSummary(Boolean.parseBoolean(value)));
    
    addColumn(item -> item.getUser().getName())
      .setHeader(Msg.get("settingsPage.realUserName"));
    addColumn(item -> Amount.format(item.getLimit()))
      .setHeader(Msg.get("settingsPage.realUserLimit"))
      .setEditorComponent(limitField);
    addColumn(UserLimitEntity::getOrder)
      .setHeader(Msg.get("settingsPage.realUserOrder"))
      .setEditorComponent(orderField);
    addColumn(new ComponentRenderer<>(item -> item.isContinuousSummary() ? VaadinIcon.CHECK.create() : new Span()))
      .setHeader(Msg.get("settingsPage.realUserContinuous"))
      .setEditorComponent(continuousField);

    addSelectionListener(itemSelected);

    getEditor().addOpenListener(editorOpen);
    getEditor().addCloseListener(saveRealUserLimit);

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
	  setItems(eshts.getUserLimitListRealUser(expenseSheet));
  }

  private UserLimitEntity getItem() {
    return getSelectedItems().iterator().next();
  }
}
