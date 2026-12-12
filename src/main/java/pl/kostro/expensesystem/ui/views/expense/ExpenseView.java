package pl.kostro.expensesystem.ui.views.expense;

import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.HasValue.ValueChangeListener;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.Component;
import lombok.extern.slf4j.Slf4j;
import pl.kostro.expensesystem.AppCtxProvider;
import pl.kostro.expensesystem.model.entity.CategoryEntity;
import pl.kostro.expensesystem.model.entity.ExpenseSheetEntity;
import pl.kostro.expensesystem.model.entity.RealUserEntity;
import pl.kostro.expensesystem.model.entity.UserEntity;
import pl.kostro.expensesystem.model.entity.UserLimitEntity;
import pl.kostro.expensesystem.model.service.ExpenseSheetService;
import pl.kostro.expensesystem.ui.views.chart.ChartView;
import pl.kostro.expensesystem.ui.views.main.MainView;
import pl.kostro.expensesystem.ui.views.month.MonthView;
import pl.kostro.expensesystem.ui.views.settings.SettingsView;
import pl.kostro.expensesystem.ui.views.settingsPage.ExpenseSheetPasswordDialog;
import pl.kostro.expensesystem.ui.views.table.TableView;
import pl.kostro.expensesystem.ui.views.userSummary.UserSummaryView;
import pl.kostro.expensesystem.utils.calendar.CalendarUtils;
import pl.kostro.expensesystem.utils.filter.Filter;
import pl.kostro.expensesystem.utils.transform.service.ExpenseSheetTransformService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Route(value = "expenseSheet", layout = MainView.class)
@RouteAlias(value = "expenseSheet/:id", layout = MainView.class)
public class ExpenseView extends ExpenseDesign implements BeforeEnterObserver {

  private final ExpenseSheetService eshs;
  private final ExpenseSheetTransformService eshts;

  private LocalDate date = LocalDate.now();
  private ExpenseSheetEntity expenseSheet;
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> editClicked = event -> {
    root.removeAll();
    root.add(new SettingsView());
  };
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> chartClicked = event -> {
    searchPanel.setVisible(false);
    mainView.removeAll();
    if (yearMenu.isEnabled()) {
      yearMenu.setEnabled(false);
      monthMenu.setVisible(false);
      filterButton.setEnabled(false);
      tableButton.setEnabled(false);
      userSummaryButton.setEnabled(false);
      mainView.add(new ChartView());
    } else {
      expenseSheet.setFilter(null);
      yearMenu.setEnabled(true);
      monthMenu.setVisible(true);
      filterButton.setEnabled(true);
      tableButton.setEnabled(true);
      userSummaryButton.setEnabled(true);
      mainView.add(new MonthView());
    }
  };
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> filterClicked = event -> {
    searchPanel.setVisible(!searchPanel.isVisible());
    categoryCombo.clear();
    userCombo.clear();
    formulaField.clear();
    commentCombo.clear();
    if (searchPanel.isVisible()) {
      prepareSearchLayout();
    } else {
      expenseSheet.setFilter(null);
      mainView.removeAll();
      mainView.add(new MonthView());
    }
  };
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> tableClicked = event -> {
    searchPanel.setVisible(false);
    mainView.removeAll();
    if (yearMenu.isEnabled()) {
      yearMenu.setEnabled(false);
      monthMenu.setVisible(false);
      filterButton.setEnabled(false);
      userSummaryButton.setEnabled(false);
      mainView.add(new TableView());
    } else {
      expenseSheet.setFilter(null);
      yearMenu.setEnabled(true);
      monthMenu.setVisible(true);
      filterButton.setEnabled(true);
      userSummaryButton.setEnabled(true);
      mainView.add(new MonthView());
    }
  };
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> userSummaryClicked = event -> {
    searchPanel.setVisible(false);
    mainView.removeAll();
    if (yearMenu.isEnabled()) {
      yearMenu.setEnabled(false);
      monthMenu.setVisible(false);
      filterButton.setEnabled(false);
      tableButton.setEnabled(false);
      mainView.add(new UserSummaryView());
    } else {
      expenseSheet.setFilter(null);
      yearMenu.setEnabled(true);
      monthMenu.setVisible(true);
      filterButton.setEnabled(true);
      tableButton.setEnabled(true);
      mainView.add(new MonthView());
    }
  };
  private final ComponentEventListener<ClickEvent<MenuItem>> yearCommand = selectedItem -> {
    date = date.withYear(Integer.parseInt(selectedItem.getSource().getText())).withDayOfMonth(1);
    VaadinSession.getCurrent().setAttribute(LocalDate.class, date);
    mainView.removeAll();
    mainView.add(new MonthView());
    checkedYear(selectedItem.getSource().getText());
  };
  private final ComponentEventListener<ClickEvent<MenuItem>> monthCommand = selectedItem -> {
    mainView.removeAll();
    date = date.withMonth(CalendarUtils.getMonthNumber(selectedItem.getSource().getText())).withDayOfMonth(1);
    VaadinSession.getCurrent().setAttribute(LocalDate.class, date);
    mainView.add(new MonthView());
    checkedMonth(selectedItem.getSource().getText());
  };

  private final ValueChangeListener<HasValue.ValueChangeEvent<CategoryEntity>> categoryChanged = event -> refreshFilter();

  private final ValueChangeListener<HasValue.ValueChangeEvent<UserLimitEntity>> userChanged = event -> refreshFilter();

  private final ValueChangeListener<HasValue.ValueChangeEvent<String>> formulaChanged = event -> refreshFilter();

  private final ValueChangeListener<HasValue.ValueChangeEvent<String>> commentChanged = event -> refreshFilter();

  private void refreshFilter() {
    UserEntity filterUser = null;
    String filterFormula = null;
    String filterComment = null;
    if (userCombo.getValue() instanceof UserLimitEntity) {
      filterUser = userCombo.getValue().getUser();
    }
    if (formulaField.getValue() != null) {
      filterFormula = formulaField.getValue().replaceAll(",", ".");
    }
    if (commentCombo.getValue() != null) {
      filterComment = commentCombo.getValue();
    }
    List<CategoryEntity> categories = new ArrayList<>();
    categories.add(categoryCombo.getValue());
    List<UserEntity> users = new ArrayList<>();
    users.add(filterUser);
    expenseSheet.setFilter(new Filter(categories, users, filterFormula, filterComment));
    mainView.removeAll();
    mainView.add(new MonthView());
  }

  public ExpenseView() {
    eshs = AppCtxProvider.getBean(ExpenseSheetService.class);
    eshts = AppCtxProvider.getBean(ExpenseSheetTransformService.class);
  }

  /** Marks the year and month of the given date as selected in the menus. */
  public void checkedDate(LocalDate date) {
    checkedYear(String.valueOf(date.getYear()));
    checkedMonth(CalendarUtils.getMonthName(date.getMonthValue() - 1));
  }

  public void checkedYear(String yearString) {
    for (MenuItem item : yearMenu.getItems()) {
      item.removeThemeNames("selected");
      if (item.getText().equals(yearString)) {
        item.addThemeNames("selected");
      }
    }
  }

  public void checkedMonth(String monthString) {
    for (MenuItem item : monthMenu.getItems()) {
      item.removeThemeNames("selected");
      if (item.getText().equals(monthString)) {
        item.addThemeNames("selected");
      }
    }
  }

  private void prepareSearchLayout() {
    categoryCombo.setItemLabelGenerator(CategoryEntity::getName);
    categoryCombo.setItems(expenseSheet.getCategoryList());
    userCombo.setItemLabelGenerator(item -> item.getUser().getName());
    userCombo.setItems(expenseSheet.getUserLimitList());
    commentCombo.setRequired(false);
    commentCombo.setItems(eshts.getAllComments(expenseSheet));
  }

  private void prepareView() {
    root.add(buildHeader(expenseSheet.getName()));
    editButton.addClickListener(editClicked);
    chartButton.addClickListener(chartClicked);
    Component content = buildContent();
    for (String year : eshts.getYearList(expenseSheet))
      yearMenu.addItem(year, yearCommand);
    filterButton.addClickListener(filterClicked);
    categoryCombo.addValueChangeListener(categoryChanged);
    userCombo.addValueChangeListener(userChanged);
    formulaField.addValueChangeListener(formulaChanged);
    commentCombo.addValueChangeListener(commentChanged);
    tableButton.addClickListener(tableClicked);
    userSummaryButton.addClickListener(userSummaryClicked);
    for (String monthName : CalendarUtils.getMonthsName())
      monthMenu.addItem(monthName, monthCommand);
    root.add(content);
    root.setFlexGrow(1, content);

    date = date.withDayOfMonth(1);
    VaadinSession.getCurrent().setAttribute(LocalDate.class, date);
    mainView.add(new MonthView());
    checkedDate(date);
  }

  @Override
  public void beforeEnter(BeforeEnterEvent event) {
    log.info("Enter");
    RealUserEntity loggedUser = VaadinSession.getCurrent().getAttribute(RealUserEntity.class);
    if (event.getRouteParameters().get("id").isEmpty()) {
      expenseSheet = loggedUser.getDefaultExpenseSheet();
    } else {
      expenseSheet = eshts.findExpenseSheet(loggedUser, Integer.parseInt(event.getRouteParameters().get("id").get()));
    }
    if (expenseSheet == null) {
      return;
    }
    expenseSheet.setFilter(null);
    eshs.fetchCategoryList(expenseSheet);
    eshs.fetchExpenseList(expenseSheet);
    eshs.fetchUserLimitList(expenseSheet);
    VaadinSession.getCurrent().setAttribute(ExpenseSheetEntity.class, expenseSheet);
    MainView.getCurrent().setActiveView("expenseSheet/" + expenseSheet.getId());
    if (expenseSheet.getSecretKey() == null) {
      expenseSheet.setSecretKey(loggedUser.getClearPassword());
      if (!expenseSheet.getUserLimitList().isEmpty()) {
        try {
          expenseSheet.getUserLimitList().get(0).getLimit();
        } catch (NullPointerException e) {
          expenseSheet.setSecretKey(null);
          new ExpenseSheetPasswordDialog().open();
          return;
        }
      }
    }
    if (!expenseSheet.getEncrypted())
      eshs.encrypt(expenseSheet);
    root.removeAll();
    if (mainView != null)
      mainView.removeAll();
    prepareView();
  }

}
