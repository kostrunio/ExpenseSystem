package pl.kostro.expensesystem.ui.components.calendar;

import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.server.VaadinSession;
import lombok.Setter;
import org.vaadin.stefan.fullcalendar.Entry;
import org.vaadin.stefan.fullcalendar.EntryClickedEvent;
import org.vaadin.stefan.fullcalendar.FullCalendar;
import org.vaadin.stefan.fullcalendar.TimeslotClickedEvent;
import org.vaadin.stefan.fullcalendar.dataprovider.AbstractEntryProvider;
import org.vaadin.stefan.fullcalendar.dataprovider.EntryQuery;
import pl.kostro.expensesystem.AppCtxProvider;
import pl.kostro.expensesystem.model.entity.ExpenseSheetEntity;
import pl.kostro.expensesystem.ui.notification.ShowNotification;
import pl.kostro.expensesystem.ui.views.day.DayView;
import pl.kostro.expensesystem.ui.views.month.MonthView;
import pl.kostro.expensesystem.utils.transform.model.UserSumChange;
import pl.kostro.expensesystem.utils.transform.service.ExpenseSheetTransformService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class ExpenseCalendar extends FullCalendar {

  private CalendarConverter converter;
  private ExpenseSheetTransformService eshts;

  @Setter
  private MonthView monthView;
  private ExpenseSheetEntity expenseSheet;
  private LocalDate date;

  private final ComponentEventListener<TimeslotClickedEvent> dateClick = event -> {
    VaadinSession.getCurrent().setAttribute(LocalDate.class, event.getDate());
    monthView.removeAll();
    monthView.add(new DayView());
  };

  private final ComponentEventListener<EntryClickedEvent> eventClick = event -> {
    VaadinSession.getCurrent().setAttribute(LocalDate.class, event.getEntry().getStartAsLocalDate());
    monthView.removeAll();
    monthView.add(new DayView());
  };

  public ExpenseCalendar() {
    converter = AppCtxProvider.getBean(CalendarConverter.class);
    eshts = AppCtxProvider.getBean(ExpenseSheetTransformService.class);
    expenseSheet = VaadinSession.getCurrent().getAttribute(ExpenseSheetEntity.class);

    options().setInitialDate(VaadinSession.getCurrent().getAttribute(LocalDate.class));
    options().setDayMaxEntryRows(4);
    setEntryProvider(new CalendarEntryProvider());

    addTimeslotClickedListener(dateClick);

    addEntryClickedListener(eventClick);

  }

  public class CalendarEntryProvider extends AbstractEntryProvider<Entry> {

    public CalendarEntryProvider() {
    }

    @Override
    public Stream<Entry> fetch(EntryQuery query) {
      date = VaadinSession.getCurrent().getAttribute(LocalDate.class);
      eshts.prepareExpenseMap(expenseSheet,
              query.getStart().toLocalDate(),
              query.getEnd().toLocalDate(),
              date.withDayOfMonth(1),
              date.withDayOfMonth(date.lengthOfMonth()));
      List<UserSumChange> listToNotify = eshts.checkSummary(expenseSheet, date);
      if (listToNotify != null) {
        for (UserSumChange sumChange : listToNotify) {
          ShowNotification.changeSummary(sumChange.getUserName(), sumChange.getPrevSum(), sumChange.getSum());
        }
      }

      monthView.fulfillTables();
      return converter.transformExpensesToEvents(expenseSheet);
    }

    @Override
    public Optional<Entry> fetchById(String id) {
      return Optional.empty();
    }
  }
}
