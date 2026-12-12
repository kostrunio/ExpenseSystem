package pl.kostro.expensesystem.ui.views.expense;

import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.card.Card;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

import pl.kostro.expensesystem.utils.msg.Msg;
import pl.kostro.expensesystem.model.entity.CategoryEntity;
import pl.kostro.expensesystem.model.entity.UserLimitEntity;

public class ExpenseDesign extends Card {
  protected VerticalLayout root;
  
  protected HorizontalLayout header;
  protected H1 titleLabel;
  protected HorizontalLayout tools;
  protected Button editButton;
  protected Button chartButton;
  
  protected VerticalLayout menusLayout;
  protected VerticalLayout expenseLayout;
  protected HorizontalLayout menuLayout;
  protected MenuBar yearMenu;
  protected Button filterButton;
  protected Button tableButton;
  protected Button userSummaryButton;
  
  protected MenuBar monthMenu;

  protected Card searchPanel;
  protected HorizontalLayout searchLayout;
  protected ComboBox<CategoryEntity> categoryCombo;
  protected ComboBox<UserLimitEntity> userCombo;
  protected TextField formulaField;
  protected ComboBox<String> commentCombo;

  protected VerticalLayout mainView;

  public ExpenseDesign() {
    addClassName("expense-design");
    setSizeFull();
    root = new VerticalLayout();
    root.setSizeFull();
    root.setSpacing(false);
    root.setPadding(false);
    add(root);
  }

  protected Component buildHeader(String name) {
    header = new HorizontalLayout();
    header.setMargin(false);

    titleLabel = new H1(name);
    titleLabel.addClassName("h1");
    titleLabel.addClassName("no-margin");
    header.add(titleLabel);

    tools = new HorizontalLayout(buildEditButton(), buildChartButton());
    tools.setMargin(false);
    header.add(tools);

    return header;
  }

  private Component buildEditButton() {
    editButton = new Button();
    editButton.setIcon(VaadinIcon.EDIT.create());
    editButton.addThemeVariants(ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_TERTIARY);
    return editButton;
  }
  
  private Component buildChartButton() {
    chartButton = new Button();
    chartButton.setIcon(VaadinIcon.LINE_CHART.create());
    chartButton.addThemeVariants(ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_TERTIARY);
    return chartButton;
  }
  
  protected Component buildContent() {
    expenseLayout = new VerticalLayout();
    expenseLayout.setSizeFull();
    expenseLayout.setMinHeight("0");
    expenseLayout.setMargin(false);
    expenseLayout.setPadding(false);
    expenseLayout.add(buildMenus());

    mainView = new VerticalLayout();
    mainView.setSizeFull();
    mainView.setMinHeight("0");
    mainView.setMargin(false);
    mainView.setPadding(false);
    mainView.setSpacing(false);
    expenseLayout.add(mainView);

    return expenseLayout;
  }
  
  private Component buildMenus() {
    menusLayout = new VerticalLayout();
    menusLayout.addClassName("menus-layout");
    menusLayout.setMargin(false);
    menusLayout.setPadding(false);
    menusLayout.add(buildYearMenu());
    menusLayout.add(buildMonthMenu());
    menusLayout.add(buildSearchLayout());
    return menusLayout;
  }
  
  private Component buildYearMenu() {
    menuLayout = new HorizontalLayout();
    menuLayout.setMargin(false);

    // yearMenu
    yearMenu = new MenuBar();
    menuLayout.add(yearMenu);

    // filterButton
    filterButton = new Button();
    filterButton.setIcon(VaadinIcon.FILTER.create());
    filterButton.addThemeVariants(ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_TERTIARY);
    filterButton.setTooltipText(Msg.get("expense.filter"));

    menuLayout.add(filterButton);
    menuLayout.setVerticalComponentAlignment(Alignment.CENTER, filterButton);

    // findButton
    tableButton = new Button();
    tableButton.setIcon(VaadinIcon.TABLE.create());
    tableButton.addThemeVariants(ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_TERTIARY);
    tableButton.setTooltipText(Msg.get("expense.find"));

    menuLayout.add(tableButton);
    menuLayout.setVerticalComponentAlignment(Alignment.CENTER, tableButton);

    // userSummaryBurron
    userSummaryButton = new Button();
    userSummaryButton.setIcon(VaadinIcon.FILE_TREE_SMALL.create());
    userSummaryButton.addThemeVariants(ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_TERTIARY);
    userSummaryButton.setTooltipText(Msg.get("expense.userSummary"));

    menuLayout.add(userSummaryButton);
    menuLayout.setVerticalComponentAlignment(Alignment.CENTER, userSummaryButton);

    return menuLayout;
  }

  private Component buildMonthMenu() {
    monthMenu = new MenuBar();
    return monthMenu;
  }

  private Component buildSearchLayout() {
    searchPanel = new Card();
    searchPanel.setVisible(false);
    searchLayout = new HorizontalLayout();
    searchLayout.setMargin(true);
    searchLayout.setWidth("auto");
    searchPanel.add(searchLayout);

    // categoryCombo
    categoryCombo = new ComboBox<>();
    categoryCombo.setLabel(Msg.get("expense.category"));
    searchLayout.add(categoryCombo);

    // userCombo
    userCombo = new ComboBox<>();
    userCombo.setLabel(Msg.get("expense.user"));
    searchLayout.add(userCombo);

    // formulaField
    formulaField = new TextField();
    formulaField.setLabel(Msg.get("expense.formula"));
    searchLayout.add(formulaField);

    // commentCombo
    commentCombo = new ComboBox<>();
    commentCombo.setLabel(Msg.get("expense.comment"));
    searchLayout.add(commentCombo);

    return searchPanel;
  }
}
