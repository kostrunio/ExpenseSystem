package pl.kostro.expensesystem.ui.components.form.expense;

import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.ComboBoxBase;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import pl.kostro.expensesystem.AppCtxProvider;
import pl.kostro.expensesystem.model.entity.CategoryEntity;
import pl.kostro.expensesystem.model.entity.ExpenseEntity;
import pl.kostro.expensesystem.model.entity.ExpenseSheetEntity;
import pl.kostro.expensesystem.model.service.ExpenseService;
import pl.kostro.expensesystem.ui.components.datepicker.LocalizedDatePickerI18n;
import pl.kostro.expensesystem.ui.views.table.TableView;
import pl.kostro.expensesystem.utils.calculator.Calculator;
import pl.kostro.expensesystem.utils.msg.Msg;
import pl.kostro.expensesystem.utils.transform.service.ExpenseSheetTransformService;

import java.time.LocalDate;

public class ExpenseForm extends ExpenseFormDesign {

  private ExpenseService es;
  private ExpenseSheetTransformService eshts;

  private ExpenseSheetEntity expenseSheet;
  private ExpenseEntity expense;
  private TableView view;

  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> saveClick = event -> {
    expense.setDate(dateField.getValue());
    expense.setCategory(categoryBox.getValue());
    expense.setUser(userBox.getValue().getUser());
    expense.setFormula(formulaField.getValue());
    if (commentBox.getValue() != null && !commentBox.getValue().isEmpty())
      expense.setComment(commentBox.getValue());
    expense.setNotify(notifyBox.getValue());
    expense.setExpenseSheet(expenseSheet);
    es.save(expense);
    if (!expenseSheet.getExpenseList().contains(expense))
      expenseSheet.getExpenseList().add(expense);
    view.refreshExpenses();
  };
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> duplicateClick = event -> {
    ExpenseEntity newExpense = new ExpenseEntity(expense.getDate(), expense.getFormula(), expense.getCategory(),
            expense.getUser(), expense.getComment(), expense.isNotify(), expense.getExpenseSheet());
    edit(newExpense);
    saveButton.setEnabled(false);
  };
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> removeClick = event -> {
    ConfirmDialog dialog = new ConfirmDialog();
    dialog.setHeader(Msg.get("expensForm.removeLabel"));
    dialog.setText(Msg.get("expensForm.removeQuestion"));
    dialog.setConfirmText(Msg.get("expensForm.removeYes"));
    dialog.setConfirmButtonTheme("error primary");
    dialog.setCancelText(Msg.get("expensForm.removeNo"));
    dialog.setCancelButtonTheme("primary");
    dialog.setCancelable(true);
    dialog.addConfirmListener(confirmEvent -> {
      eshts.removeExpense(expense, expenseSheet);
      es.remove(expense);
      view.refreshExpenses();
    });
    dialog.open();
  };

  private final ComponentEventListener<ComboBoxBase.CustomValueSetEvent<ComboBox<String>>> addComment = event -> commentBox.setValue(event.getDetail());

  private void verifyFormulaChanged(HasValue.ValueChangeEvent<?> event) {
    verifyFormula(formulaField.getValue());
  }

  public ExpenseForm() {
    es = AppCtxProvider.getBean(ExpenseService.class);
    eshts = AppCtxProvider.getBean(ExpenseSheetTransformService.class);
    setLabels();
    configureComponents();
  }

  private void setLabels() {
    saveButton.setText(Msg.get("expensForm.save"));
    dateField.setLabel(Msg.get("expensForm.date"));
    categoryBox.setLabel(Msg.get("expensForm.category"));
    userBox.setLabel(Msg.get("expensForm.user"));
    formulaField.setLabel(Msg.get("expensForm.formula"));
    commentBox.setLabel(Msg.get("expensForm.comment"));
    notifyBox.setLabel(Msg.get("expensForm.notify"));
  }

  private void configureComponents() {
    dateField.setI18n(LocalizedDatePickerI18n.create(UI.getCurrent().getLocale()));
    dateField.addValueChangeListener(this::verifyFormulaChanged);

    categoryBox.setItemLabelGenerator(CategoryEntity::getName);
    categoryBox.setRequired(true);
    categoryBox.addValueChangeListener(this::verifyFormulaChanged);

    userBox.setItemLabelGenerator(item -> item.getUser().getName());
    userBox.setRequired(true);
    userBox.addValueChangeListener(this::verifyFormulaChanged);

    formulaField.focus();
    formulaField.addValueChangeListener(this::verifyFormulaChanged);

    commentBox.setRequired(false);
    commentBox.setAllowCustomValue(true);
    commentBox.addCustomValueSetListener(addComment);
    commentBox.addValueChangeListener(this::verifyFormulaChanged);

    notifyBox.addValueChangeListener(this::verifyFormulaChanged);

    saveButton.addClickShortcut(Key.ENTER);
    saveButton.addClickListener(saveClick);

    duplicateButton.addClickListener(duplicateClick);

    removeButton.addClickListener(removeClick);

    setVisible(false);
  }

  public void prepare(ExpenseSheetEntity expenseSheet, TableView view) {
    this.expenseSheet = expenseSheet;
    this.view = view;
    categoryBox.setItems(expenseSheet.getCategoryList());
    userBox.setItems(expenseSheet.getUserLimitList());
    commentBox.setItems(eshts.getAllComments(expenseSheet));
  }

  private void verifyFormula(Object formula) {
      saveButton.setEnabled(formula != null && !formula.toString().isEmpty() && Calculator.verifyAllowed(formula.toString()));
  }

  public void edit(ExpenseEntity expense) {
    this.expense = expense;
    if (expense.getDate() != null)
      dateField.setValue(expense.getDate());
    else
      dateField.setValue(LocalDate.now());
    if (expense.getCategory() != null)
      categoryBox.setValue(expense.getCategory());
    else
      categoryBox.setValue(expenseSheet.getCategoryList().get(0));
    if (expense.getUser() != null)
      userBox.setValue(eshts.getUserLimitForUser(expense.getUser(), expenseSheet));
    else
      userBox.setValue(expenseSheet.getUserLimitList().get(0));
    formulaField.focus();
    if (expense.getFormula() != null)
      formulaField.setValue(expense.getFormula());
    else
      formulaField.setValue("");
    if (expense.getComment() != null)
      commentBox.setValue(expense.getComment());
    else
      commentBox.setValue("");
    if (expense.isNotify() || (expense.getDate() != null && expense.getDate().isAfter(LocalDate.now()))) {
      notifyBox.setValue(expense.isNotify());
      notifyBox.setVisible(true);
    }
    if (expense.getId() != null) {
      if (expense.getId() == 0) {
        duplicateButton.setEnabled(false);
        removeButton.setEnabled(false);
      } else
        duplicateButton.setEnabled(true);
      removeButton.setEnabled(true);
    } else {
      duplicateButton.setEnabled(false);
      removeButton.setEnabled(false);
    }
    setVisible(expense != null);
    saveButton.setEnabled(false);
  }

}
