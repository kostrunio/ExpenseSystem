package pl.kostro.expensesystem.ui.views.table;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.card.Card;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import pl.kostro.expensesystem.ui.components.form.expense.ExpenseForm;
import pl.kostro.expensesystem.model.entity.CategoryEntity;
import pl.kostro.expensesystem.model.entity.ExpenseEntity;
import pl.kostro.expensesystem.model.entity.UserLimitEntity;

public class TableDesign extends VerticalLayout {
  protected Card actionPanel = new Card();
  protected HorizontalLayout actionsLayout = new HorizontalLayout();
  protected DatePicker fromDateField = new DatePicker();
  protected DatePicker toDateField = new DatePicker();
  protected ComboBox<CategoryEntity> categoryBox = new ComboBox<>();
  protected ComboBox<UserLimitEntity> userBox = new ComboBox<>();
  protected TextField formulaField = new TextField();
  protected ComboBox<java.lang.String> commentBox = new ComboBox<>();
  protected Button newExpenseButton = new Button();
  protected HorizontalLayout workingLayout = new HorizontalLayout();
  protected Grid<ExpenseEntity> expenseGrid = new Grid<>();
  protected ExpenseForm expenseForm = new ExpenseForm();
  protected Anchor exportLink = new Anchor();
  protected Button exportButton = new Button();

  public TableDesign() {
    setSizeFull();
    setMinHeight("0");
    setMargin(false);
    exportLink.add(exportButton);
    add(createActionPanel(), newExpenseButton, createWorkingLayout(), exportLink);
    setHorizontalComponentAlignment(Alignment.END, newExpenseButton);
    setHorizontalComponentAlignment(Alignment.END, exportLink);
  }

  private Component createActionPanel() {
    actionPanel.setSizeUndefined();
    actionsLayout.setWidthFull();
    actionsLayout.setMargin(true);
    fromDateField.setWidth("144px");
    toDateField.setWidth("144px");
    categoryBox.setWidth("144px");
    userBox.setWidth("144px");
    actionsLayout.add(fromDateField, toDateField, categoryBox, userBox, formulaField, commentBox);
    actionPanel.add(actionsLayout);
    return actionPanel;
  }

  private Component createWorkingLayout() {
    workingLayout.setSizeFull();
    workingLayout.setMinHeight("0");
    expenseGrid.setSizeFull();
    expenseGrid.addThemeVariants(GridVariant.ROW_STRIPES);
    expenseForm.setWidth("18rem");
    workingLayout.add(expenseGrid, expenseForm);
    workingLayout.setVerticalComponentAlignment(Alignment.START, expenseForm);
    return workingLayout;
  }
}
