package pl.kostro.expensesystem.ui.views.settings;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.UI;
import lombok.extern.slf4j.Slf4j;
import pl.kostro.expensesystem.AppCtxProvider;
import pl.kostro.expensesystem.model.entity.ExpenseSheetEntity;
import pl.kostro.expensesystem.model.entity.RealUserEntity;
import pl.kostro.expensesystem.model.service.ExpenseSheetService;
import pl.kostro.expensesystem.model.service.RealUserService;
import pl.kostro.expensesystem.ui.views.main.MainView;
import pl.kostro.expensesystem.ui.views.settingsPage.ExpenseSheetEditListener;
import pl.kostro.expensesystem.ui.views.settingsPage.ExpenseSheetEditPasswordDialog;
import pl.kostro.expensesystem.ui.views.settingsPage.ExpenseSheetEditDialog;
import pl.kostro.expensesystem.ui.views.settingsPage.ExpenseSheetPasswordChangeListener;
import pl.kostro.expensesystem.utils.msg.Msg;

import java.text.MessageFormat;

@Slf4j
public class SettingsView extends SettingsDesign implements ExpenseSheetEditListener, ExpenseSheetPasswordChangeListener {

  private ExpenseSheetService eshs;
  private RealUserService rus;
  private ExpenseSheetEntity expenseSheet;
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> editClick = event -> new ExpenseSheetEditDialog(SettingsView.this, expenseSheet).open();
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> passwordClick = event -> new ExpenseSheetEditPasswordDialog(SettingsView.this).open();
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> removeClick = event -> {
    ConfirmDialog dialog = new ConfirmDialog();
    dialog.setHeader(Msg.get("settingsPage.removeSheetLabel"));
    dialog.setText(MessageFormat.format(Msg.get("settingsPage.removeSheetQuestion"), expenseSheet.getName()));
    dialog.setConfirmText(Msg.get("settingsPage.removeSheetYes"));
    dialog.setConfirmButtonTheme("error primary");
    dialog.setCancelText(Msg.get("settingsPage.removeSheetNo"));
    dialog.setCancelButtonTheme("primary");
    dialog.setCancelable(true);
    dialog.addConfirmListener(confirmEvent -> {
      rus.removeExpenseSheetFromUsers(expenseSheet);
      eshs.removeExpenseSheet(expenseSheet);
      RealUserEntity loggedUser = VaadinSession.getCurrent().getAttribute(RealUserEntity.class);
      loggedUser = rus.refresh(loggedUser);
      if (loggedUser.getDefaultExpenseSheet() == null && !loggedUser.getExpenseSheetList().isEmpty())
        rus.setDefaultExpenseSheet(loggedUser, loggedUser.getExpenseSheetList().get(0));
      VaadinSession.getCurrent().setAttribute(ExpenseSheetEntity.class, null);
      MainView.getCurrent().refresh();
      UI.getCurrent().navigate("");
    });
    dialog.open();
  };

  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> backClick = event -> UI.getCurrent().navigate("");

  public SettingsView() {
    eshs = AppCtxProvider.getBean(ExpenseSheetService.class);
    rus = AppCtxProvider.getBean(RealUserService.class);
    log.info("create");
    this.expenseSheet = VaadinSession.getCurrent().getAttribute(ExpenseSheetEntity.class);
    setLabels();
    editButton.addClickListener(editClick);
    passwordButton.addClickListener(passwordClick);
    removeButton.addClickListener(removeClick);
    categoryGrid.setAddCategoryButton(addCategoryButton);
    categoryGrid.setMoveUpCategoryButton(moveUpCategoryButton);
    categoryGrid.setMoveDownCategoryButton(moveDownCategoryButton);
    categoryGrid.setDeleteCategoryButton(deleteCategoryButton);
    realUserGrid.setAddUserLimitButton(addRealUserButton);
    realUserGrid.setDeleteUserLimitButton(deleteRealUserButton);
    userGrid.setAddUserLimitButton(addUserButton);
    userGrid.setDeleteUserLimitButton(deleteUserButton);
    backButton.addClickListener(backClick);
    disableAllButtons();
    
    if (expenseSheet != null) {
      titleLabel.setText(expenseSheet.getName());
      categoryGrid.refreshValues();
      realUserGrid.refreshValues();
      userGrid.refreshValues();
    } else {
      headerLayout.setVisible(false);
    }
  }
  
  private void setLabels() {
    editButton.setTooltipText(Msg.get("settingsPage.changeName"));
    passwordButton.setTooltipText(Msg.get("settingsPage.changePassword"));
    removeButton.setTooltipText(Msg.get("settingsPage.removeSheet"));
    categoryPanel.setTitle(Msg.get("settingsPage.categoryLabel"));
    realUserPanel.setTitle(Msg.get("settingsPage.realUserLabel"));
    userPanel.setTitle(Msg.get("settingsPage.userLabel"));
    backButton.setText(Msg.get("settingsPage.back"));
  }
  
  private void disableAllButtons() {
    moveUpCategoryButton.setEnabled(false);
    moveDownCategoryButton.setEnabled(false);
    deleteCategoryButton.setEnabled(false);
    deleteRealUserButton.setEnabled(false);
    deleteUserButton.setEnabled(false);
  }

  @Override
  public void expenseSheetNameEdited(String nameName) {
    expenseSheet.setName(nameName);
    eshs.merge(expenseSheet);
    MainView.getCurrent().refresh();
    titleLabel.setText(nameName);
  }

  @Override
  public void expenseSheetPasswordChanged(String newPassword) {
    eshs.decrypt(expenseSheet);
    expenseSheet.setSecretKey(newPassword);
    eshs.encrypt(expenseSheet);
  }

}
