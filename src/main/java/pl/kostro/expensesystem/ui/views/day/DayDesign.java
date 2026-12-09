package pl.kostro.expensesystem.ui.views.day;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.componentfactory.gridlayout.GridLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import pl.kostro.expensesystem.model.entity.UserLimitEntity;

public class DayDesign extends VerticalLayout {
  protected HorizontalLayout navigationLayout = new HorizontalLayout();
  protected Button previousDayButton = new Button();
  protected DatePicker thisDateField = new DatePicker();
  protected Button nextDayButton = new Button();

  protected Div dayLayout = new Div();
  protected Div categoryListPanel = new Div();
  protected Div categoryGrid = new Div();
  protected Button backButton = new Button();

  protected Div expenseListPanel = new Div();
  protected VerticalLayout expenseListLayout = new VerticalLayout();
  protected Span categoryLabel = new Span();
  protected GridLayout expenseGrid = new GridLayout(5, 1);

  protected HorizontalLayout addExpenseLayout = new HorizontalLayout();
  protected ComboBox<UserLimitEntity> userCombo = new ComboBox<>();
  protected TextField formulaField = new TextField();
  protected ComboBox<String> commentCombo = new ComboBox<>();
  protected Checkbox notifyCheckbox = new Checkbox("notify me");
  protected Button saveButton = new Button();

  public DayDesign() {
    setSizeFull();
    setSpacing(false);
    setMargin(false);
    add(createaNavigationLayout(), createDayLayout());
    setHorizontalComponentAlignment(Alignment.CENTER, navigationLayout);
  }

  private Component createaNavigationLayout() {
    previousDayButton.setIcon(VaadinIcon.ARROW_LEFT.create());
    previousDayButton.setClassName("icon-only borderless");
    nextDayButton.setIcon(VaadinIcon.ARROW_RIGHT.create());
    nextDayButton.setClassName("icon-only borderless");

    navigationLayout.setMargin(true);
    navigationLayout.add(previousDayButton, thisDateField, nextDayButton);
    navigationLayout.setVerticalComponentAlignment(Alignment.CENTER, previousDayButton);
    navigationLayout.setVerticalComponentAlignment(Alignment.CENTER, thisDateField);
    return navigationLayout;
  }

  private Component createDayLayout() {
    dayLayout.setClassName("day-layout");
    dayLayout.setWidth("100%");
    dayLayout.add(createCategoryListPanel(), createExpenseListPanel());
    return dayLayout;
  }

  private Component createCategoryListPanel() {
    categoryListPanel.setWidth("50%");
    categoryListPanel.setClassName("categorylist-panel");

    VerticalLayout layout = new VerticalLayout();
    layout.setMargin(false);
    layout.add(createCategoryGrid(), backButton);

    categoryListPanel.add(layout);
    return categoryListPanel;
  }

  private Component createCategoryGrid() {
    categoryGrid.setWidth("100%");
    categoryGrid.setClassName("category-grid");
    return categoryGrid;
  }

  private Component createExpenseListPanel() {
    expenseListPanel.setWidth("50%");
    expenseListPanel.setClassName("expenselist-panel");

    expenseListPanel.add(createExpenseListLayout(), createLayout());
    return expenseListPanel;
  }

  private Component createExpenseListLayout() {
    expenseListLayout.setClassName("expense-list");
    expenseListLayout.setSpacing(false);
    expenseListLayout.setMargin(false);
    expenseListLayout.add(createCategoryLabel(), createExpenseGrid());
    expenseListLayout.setHorizontalComponentAlignment(Alignment.CENTER, categoryLabel);
    return expenseListLayout;
  }

  private Component createCategoryLabel() {
    categoryLabel.setClassName("category-label");
    return categoryLabel;
  }

  private Component createExpenseGrid() {
    expenseGrid.setClassName("expense-grid");
    expenseGrid.setSpacing(true);
    expenseGrid.setMargin(true);
    expenseGrid.setWidth("100%");
    return expenseGrid;
  }

  private Component createLayout() {
    VerticalLayout layout = new VerticalLayout();
    layout.setMargin(false);
    layout.add(createAddExpenseLayout(), createNotifyCheckbox(), createSaveButton());
    return layout;
  }

  private Component createAddExpenseLayout() {
    addExpenseLayout.setClassName("add-expense");
    addExpenseLayout.add(createUserCombo(), createFormulaField(), createCommentCombo());
    return addExpenseLayout;
  }

  private Component createUserCombo() {
    userCombo.setClassName("add-expense-field");
    userCombo.setWidth("100%");
    return userCombo;
  }

  private Component createFormulaField() {
    formulaField.setClassName("add-expense-field");
    formulaField.setWidth("100%");
    return formulaField;
  }

  private Component createCommentCombo() {
    commentCombo.setClassName("add-expense-field");
    commentCombo.setWidth("100%");
    return categoryLabel;
  }

  private Component createNotifyCheckbox() {
    notifyCheckbox.setVisible(false);
    return notifyCheckbox;
  }

  private Component createSaveButton() {
    saveButton.setClassName("friendly");
    return saveButton;
  }
}
