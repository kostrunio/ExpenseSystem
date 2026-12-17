package pl.kostro.expensesystem.ui.views.day;

import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.ComboBoxBase;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.HasValue.ValueChangeListener;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import lombok.extern.slf4j.Slf4j;
import pl.kostro.expensesystem.ui.components.datepicker.LocalizedDatePickerI18n;
import pl.kostro.expensesystem.utils.amount.Amount;
import pl.kostro.expensesystem.AppCtxProvider;
import pl.kostro.expensesystem.model.entity.CategoryEntity;
import pl.kostro.expensesystem.model.entity.ExpenseEntity;
import pl.kostro.expensesystem.model.entity.ExpenseSheetEntity;
import pl.kostro.expensesystem.model.service.ExpenseService;
import pl.kostro.expensesystem.ui.views.month.MonthView;
import pl.kostro.expensesystem.utils.calculator.Calculator;
import pl.kostro.expensesystem.utils.msg.Msg;
import pl.kostro.expensesystem.utils.transform.model.CategoryExpense;
import pl.kostro.expensesystem.utils.transform.model.DateExpense;
import pl.kostro.expensesystem.utils.transform.service.ExpenseSheetTransformService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class DayView extends DayDesign {
  
  private ExpenseService es;
  private ExpenseSheetTransformService eshts;

  private ExpenseSheetEntity expenseSheet;
  private LocalDate date;
  private CategoryEntity category;
  private ExpenseEntity expense;
  private boolean modify;

  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> prevClicked = event -> {
    VaadinSession.getCurrent().setAttribute(LocalDate.class, date.minusDays(1));
    removeAll();
    add(new DayView());
  };
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> nextClicked = event -> {
    VaadinSession.getCurrent().setAttribute(LocalDate.class, date.plusDays(1));
    removeAll();
    add(new DayView());
  };
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> backClicked = event -> {
    removeAll();
    add(new MonthView());
  };
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> categoryClicked = event -> {
    if (ComponentUtil.getData(event.getSource(), CategoryEntity.class) instanceof CategoryEntity selectedCategory) {
      category = selectedCategory;
      prepareExpenseListLayout();
    }
  };
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> expenseClicked = event -> {
    if (ComponentUtil.getData(event.getSource(), ExpenseEntity.class) instanceof ExpenseEntity selectedExpense) {
      buildAddNewExpense(selectedExpense, true);
    }
  };
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> removeClicked = event -> {
    if (ComponentUtil.getData(event.getSource(), ExpenseEntity.class) instanceof ExpenseEntity expense) {
      ConfirmDialog dialog = new ConfirmDialog();
      dialog.setHeader(Msg.get("category.removeLabel"));
      dialog.setText(Msg.get("category.removeQuestion"));
      dialog.setConfirmText(Msg.get("category.removeYes"));
      dialog.setConfirmButtonTheme("error primary");
      dialog.setCancelText(Msg.get("category.removeNo"));
      dialog.setCancelButtonTheme("primary");
      dialog.setCancelable(true);
      dialog.addConfirmListener(confirmEvent -> {
        eshts.removeExpense(expense, expenseSheet);
        es.remove(expense);
        prepareCategoryListLayout();
        prepareExpenseListLayout();
      });
      dialog.open();
    }
  };
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> saveClicked = event -> {
    if (userCombo.getValue() != null) {
      if (modify) {
        eshts.removeExpense(expense, expenseSheet);
        es.remove(expense);
      }
      expense.setUser(userCombo.getValue().getUser());
      expense.setFormula(formulaField.getValue().startsWith("=") ? formulaField.getValue().substring(1) : formulaField.getValue());
      if (commentCombo.getValue() != null)
        expense.setComment(commentCombo.getValue());
      expense.setNotify(notifyCheckbox.getValue());
      expense.setExpenseSheet(expenseSheet);
      es.save(expense);
      eshts.addExpense(expense, expenseSheet);
      prepareCategoryListLayout();
      prepareExpenseListLayout();
    }
  };
  private final ValueChangeListener<HasValue.ValueChangeEvent<LocalDate>> dateChanged = event -> {
    VaadinSession.getCurrent().setAttribute(LocalDate.class, event.getValue());
    removeAll();
    add(new DayView());
  };
  private final ComponentEventListener<ComboBoxBase.CustomValueSetEvent<ComboBox<String>>> addComment = event -> commentCombo.setValue(event.getDetail());
  private void verifyFormulaChanged(HasValue.ValueChangeEvent<?> event) {
    verifyFormula(formulaField.getValue());
  }

  public DayView() {
    es = AppCtxProvider.getBean(ExpenseService.class);
    eshts = AppCtxProvider.getBean(ExpenseSheetTransformService.class);
    log.info("create");
    expenseSheet = VaadinSession.getCurrent().getAttribute(ExpenseSheetEntity.class);
    category = expenseSheet.getCategoryList().get(0);
    date = VaadinSession.getCurrent().getAttribute(LocalDate.class);

    setLabels();
    thisDateField.setI18n(LocalizedDatePickerI18n.create(UI.getCurrent().getLocale()));
    thisDateField.setValue(date);
    previousDayButton.addClickListener(prevClicked);
    thisDateField.addValueChangeListener(dateChanged);
    nextDayButton.addClickListener(nextClicked);

    prepareCategoryListLayout();
    backButton.addClickListener(backClicked);

    userCombo.setRequired(true);
    userCombo.setItemLabelGenerator(item -> item.getUser().getName());
    userCombo.setItems(expenseSheet.getUserLimitList());
    userCombo.addValueChangeListener(this::verifyFormulaChanged);
    formulaField.addValueChangeListener(this::verifyFormulaChanged);
    commentCombo.setRequired(false);
    commentCombo.setAllowCustomValue(true);
    commentCombo.addCustomValueSetListener(addComment);
    commentCombo.addValueChangeListener(this::verifyFormulaChanged);
    saveButton.addClickShortcut(Key.ENTER);
    saveButton.addClickListener(saveClicked);
    prepareExpenseListLayout();
  }

  private void setLabels() {
    backButton.setText(Msg.get("day.back"));
    userCombo.setLabel(Msg.get("newExpense.user"));
    formulaField.setLabel(Msg.get("newExpense.formula"));
    commentCombo.setLabel(Msg.get("newExpense.comment"));
    notifyCheckbox.setLabel(Msg.get("newExpense.notify"));
    saveButton.setText(Msg.get("newExpense.save"));
    
  }

  private void prepareCategoryListLayout() {
    categoryGrid.removeAll();

    for (CategoryEntity category : expenseSheet.getCategoryList()) {
      VerticalLayout vertLay = new VerticalLayout();
      vertLay.setMargin(false);
      vertLay.setSpacing(false);
      vertLay.addClassName("category-button");
      categoryGrid.add(vertLay);

      Span catLabel = new Span(category.getName());
      vertLay.add(catLabel);
      vertLay.setHorizontalComponentAlignment(Alignment.CENTER, catLabel);

      Button expButton = new Button();
      vertLay.add(expButton);
      vertLay.setHorizontalComponentAlignment(Alignment.CENTER, expButton);
      DateExpense dateExpenseMap = eshts.getDateExpenseMap(expenseSheet, date);
      if (dateExpenseMap == null || dateExpenseMap.getCategoryExpenseMap().get(category) == null)
        expButton.setText(Amount.format(BigDecimal.ZERO));
      else {
        CategoryExpense categoryExpenseMap = dateExpenseMap.getCategoryExpenseMap().get(category);
        expButton.setText(Amount.format(categoryExpenseMap.getSum()));
      }
      ComponentUtil.setData(expButton, CategoryEntity.class, category);
      expButton.addClickListener(categoryClicked);
    }
  }

  private void prepareExpenseListLayout() {
    expenseGrid.removeAllComponents();
    categoryLabel.setText(category.getName());
    List<ExpenseEntity> expenseList;
    DateExpense dateExpenseMap = eshts.getDateExpenseMap(expenseSheet, date);
    if (dateExpenseMap == null || dateExpenseMap.getCategoryExpenseMap().get(category) == null)
      expenseList = new ArrayList<>();
    else {
      expenseList = dateExpenseMap.getCategoryExpenseMap().get(category).getExpenseList();
    }
    expenseGrid.setColumns(5);
    expenseGrid.setRows(expenseList.isEmpty() ? 1 : expenseList.size());

    for (int i = 0; i < expenseList.size(); i++) {
      ExpenseEntity expense = expenseList.get(i);
      Span user = new Span(expense.getUser().getName());
      expenseGrid.addComponent(user, 0, i);

      Button valueButton = new Button();
      valueButton.setText(expense.getValue().toString());
      ComponentUtil.setData(valueButton, ExpenseEntity.class, expense);
      expenseGrid.addComponent(valueButton, 1, i);

      valueButton.addClickListener(expenseClicked);

      Span comment = new Span(expense.getComment());
      expenseGrid.addComponent(comment, 2, i);

      Button removeButton = new Button();
      removeButton.setIcon(VaadinIcon.TRASH.create());
      removeButton.addThemeVariants(ButtonVariant.LUMO_ICON);
      removeButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
      ComponentUtil.setData(removeButton, ExpenseEntity.class, expense);
      removeButton.addClickListener(removeClicked);
      expenseGrid.addComponent(removeButton, 3, i);
      
      if (expense.isNotify()) {
        Span notifyLabel = new Span();
        notifyLabel.add(VaadinIcon.ENVELOPE.create());
        expenseGrid.addComponent(notifyLabel, 4, i);
      }
    }
    buildAddNewExpense(new ExpenseEntity(date, "", category, expenseSheet.getUserLimitList().get(0).getUser(), "", date.isAfter(LocalDate.now()), expenseSheet), false);
  }

  private void verifyFormula(Object formula) {
      saveButton.setEnabled(formula != null && !formula.toString().isEmpty() && Calculator.verifyAllowed(formula.toString()));
  }

  public void buildAddNewExpense(ExpenseEntity expense, Boolean modify) {
    this.expense = expense;
    this.modify = modify;
    
    if (expense.getUser() != null)
      userCombo.setValue(eshts.getUserLimitForUser(expense.getUser(), expenseSheet));
    else
      userCombo.setValue(expenseSheet.getUserLimitList().get(0));

    formulaField.focus();
    formulaField.setValue(expense.getFormula());

    commentCombo.setItems(String::contains, eshts.getCommentForCategory(expenseSheet, expense.getCategory()));
    commentCombo.setValue(expense.getComment());
    
    if (expense.isNotify() || expense.getDate().isAfter(LocalDate.now())) {
      notifyCheckbox.setValue(expense.isNotify());
      notifyCheckbox.setVisible(true);
    }
  }
}
