package pl.kostro.expensesystem.ui.views.month;

import com.google.common.eventbus.Subscribe;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.HasValue.ValueChangeListener;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.page.Page;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.component.ComponentEventListener;
import lombok.extern.slf4j.Slf4j;
import org.vaadin.addons.componentfactory.monthpicker.MonthPicker;
import pl.kostro.expensesystem.ui.event.ExpenseSystemEvent.BrowserResizeEvent;
import pl.kostro.expensesystem.ui.event.ExpenseSystemEventBus;
import pl.kostro.expensesystem.ui.views.expense.ExpenseView;
import pl.kostro.expensesystem.utils.calendar.CalendarUtils;

import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.Arrays;
import java.util.Locale;

@Slf4j
public class MonthView extends MonthDesign {

  private LocalDate date;

  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> prevClick = event -> {
    VaadinSession.getCurrent().setAttribute(LocalDate.class, date.minusMonths(1));
    showCalendar();
  };
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> nextClick = event -> {
    VaadinSession.getCurrent().setAttribute(LocalDate.class, date.plusMonths(1));
    showCalendar();
  };
  private final ValueChangeListener<HasValue.ValueChangeEvent<YearMonth>> monthChanged = event -> {
    VaadinSession.getCurrent().setAttribute(LocalDate.class, event.getValue().atDay(1));
    showCalendar();
  };

  public MonthView() {
    log.info("create");
    ExpenseSystemEventBus.register(this);
    previousMonthButton.addClickShortcut(Key.ARROW_LEFT);
    previousMonthButton.addClickListener(prevClick);
    nextMonthButton.addClickShortcut(Key.ARROW_RIGHT);
    nextMonthButton.addClickListener(nextClick);
    firstDateField.setI18n(new DatePicker.DatePickerI18n().setDateFormat("yyyy-MM-dd"));
    thisMonthField.seti18n(new MonthPicker.MonthPickerI18n()
            .setMonthNames(Arrays.stream(Month.values())
                    .map(month -> month.getDisplayName(TextStyle.FULL, Locale.getDefault()))
                    .toList())
            .setFormat("MMMM YYYY"));
    thisMonthField.addValueChangeListener(monthChanged);
    lastDateField.setI18n(new DatePicker.DatePickerI18n().setDateFormat("yyyy-MM-dd"));

    setCalendarSize();
    showCalendar();
  }

  public void showCalendar() {
/*    if (getParent() != null && getParent().getParent().getParent().getParent() instanceof ExpenseView) {
      ((ExpenseView)getParent().getParent().getParent().getParent()).checkedYear(date.getYear()+"");
      ((ExpenseView)getParent().getParent().getParent().getParent()).checkedMonth(CalendarUtils.getMonthName(date.getMonthValue()-1));
    }*/
    date = VaadinSession.getCurrent().getAttribute(LocalDate.class).withDayOfMonth(1);
    thisMonthField.setValue(YearMonth.from(date));
    firstDateField.setValue(date.withDayOfMonth(1));
    lastDateField.setValue(date.withDayOfMonth(date.lengthOfMonth()));
    monthCalendar.setMonthView(this);
//    monthCalendar.setStartDate(firstDateField.getValue().atStartOfDay(ZoneId.systemDefault()));
//    monthCalendar.setEndDate(lastDateField.getValue().atStartOfDay(ZoneId.systemDefault()));
  }

  public void fulfillTables() {
    categoryTable.fulfill();
    userLimitTable.fulfill(date);
  }

  private void setCalendarSize() {
/*    if (Page.getCurrent().getBrowserWindowWidth() < 800) {
      monthCalendar.setWidth(Page.getCurrent().getBrowserWindowWidth()-30+"px");
      monthCalendar.setHeight(Page.getCurrent().getBrowserWindowWidth()-30+"px");
    }*/
  }

  @Subscribe
  public void browserResized(final BrowserResizeEvent event) {
    setCalendarSize();
  }


}
