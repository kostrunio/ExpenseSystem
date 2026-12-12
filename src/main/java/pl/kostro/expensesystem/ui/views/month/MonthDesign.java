package pl.kostro.expensesystem.ui.views.month;

import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import org.vaadin.addons.componentfactory.monthpicker.MonthPicker;
import pl.kostro.expensesystem.ui.components.calendar.ExpenseCalendar;
import pl.kostro.expensesystem.ui.components.grid.CategorySumGrid;
import pl.kostro.expensesystem.ui.components.grid.UserLimitSumLeftGrid;

public class MonthDesign extends HorizontalLayout {
  protected VerticalLayout calendarLayout = new VerticalLayout();
  protected HorizontalLayout navigationLayout = new HorizontalLayout();
  protected Button previousMonthButton = new Button();
  protected MonthPicker thisMonthField = new MonthPicker();
  protected Button nextMonthButton = new Button();
  protected ExpenseCalendar monthCalendar = new ExpenseCalendar();
  protected VerticalLayout summaryLayout = new VerticalLayout();
  protected HorizontalLayout dateLayout = new HorizontalLayout();
  protected DatePicker firstDateField = new DatePicker();
  protected DatePicker lastDateField = new DatePicker();
  protected CategorySumGrid categoryTable = new CategorySumGrid();
  protected UserLimitSumLeftGrid userLimitTable = new UserLimitSumLeftGrid();

  public MonthDesign() {
    setSizeFull();
//    setMargin(false);
    setJustifyContentMode(JustifyContentMode.START);
    add(createCalendarLayout(), createSummaryLayout());
  }

  private Component createCalendarLayout() {
    calendarLayout.setWidth("710px");
    calendarLayout.setSpacing(false);
    calendarLayout.setMargin(false);
    calendarLayout.setPadding(false);
    monthCalendar.setWidthFull();
    monthCalendar.setHeight("700px");
    monthCalendar.addClassName("month-calendar");
    calendarLayout.add(createNavigationLayout(), monthCalendar);
    calendarLayout.setHorizontalComponentAlignment(Alignment.START, navigationLayout, monthCalendar);
    return calendarLayout;
  }

  private Component createNavigationLayout() {
    navigationLayout.setWidthFull();
    navigationLayout.setSpacing(false);
//    navigationLayout.setMargin(true);
    previousMonthButton.setIcon(VaadinIcon.ARROW_LEFT.create());
    previousMonthButton.addThemeVariants(ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_TERTIARY);
//    thisMonthField.setWidth("180px");
    nextMonthButton.setIcon(VaadinIcon.ARROW_RIGHT.create());
    nextMonthButton.addThemeVariants(ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_TERTIARY);
    navigationLayout.add(previousMonthButton, thisMonthField, nextMonthButton);
    navigationLayout.setJustifyContentMode(JustifyContentMode.CENTER);
    return navigationLayout;
  }

  private Component createSummaryLayout() {
    summaryLayout.setClassName("summary-layout");
    summaryLayout.setSizeUndefined();
    summaryLayout.setMargin(false);
    summaryLayout.setPadding(false);
    categoryTable.setWidth("310px");
    userLimitTable.setWidth("310px");
    summaryLayout.add(createDateLayout(), categoryTable, userLimitTable);
//    summaryLayout.setHorizontalComponentAlignment(Alignment.CENTER, dateLayout);
//    summaryLayout.setHorizontalComponentAlignment(Alignment.CENTER, categoryTable);
//    summaryLayout.setHorizontalComponentAlignment(Alignment.CENTER, userLimitTable);
    return summaryLayout;
  }

  private Component createDateLayout() {
    firstDateField.setWidth("140px");
    firstDateField.setEnabled(false);
    lastDateField.setWidth("140px");
    lastDateField.setEnabled(false);
    dateLayout.add(firstDateField, lastDateField);
    dateLayout.setVerticalComponentAlignment(Alignment.START, firstDateField);
    return dateLayout;
  }
}
