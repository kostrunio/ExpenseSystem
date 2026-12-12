package pl.kostro.expensesystem.ui.components.calendar;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.vaadin.stefan.fullcalendar.Entry;
import pl.kostro.expensesystem.ui.components.Amount;
import pl.kostro.expensesystem.model.entity.ExpenseSheetEntity;
import pl.kostro.expensesystem.model.entity.UserLimitEntity;
import pl.kostro.expensesystem.utils.transform.model.DateExpense;
import pl.kostro.expensesystem.utils.transform.model.UserLimitExpense;
import pl.kostro.expensesystem.utils.transform.service.ExpenseSheetTransformService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

@Component
public class CalendarConverter {

  private static final List<String> ENTRY_COLORS = List.of("#b0bcd5", "#ffffff", "#d7ddea", "#c4cde0");

  private ExpenseSheetTransformService eshts;

  @Autowired
  public CalendarConverter(ExpenseSheetTransformService eshts) {
    this.eshts = eshts;
  }

  public Stream<Entry> transformExpensesToEvents(ExpenseSheetEntity expenseSheet) {
    Set<LocalDate> dateSet = expenseSheet.getDateExpenseMap().keySet();
    List<Entry> calendarEvents = new ArrayList<>();
    Entry event;
    for (LocalDate date : dateSet) {
      DateExpense dateExpense = expenseSheet.getDateExpenseMap().get(date);

      // userLimit events
      for (UserLimitEntity userLimit : eshts.getUserLimitListDesc(expenseSheet)) {
        UserLimitExpense userLimitExpenseMap = dateExpense.getUserLimitExpenseMap().get(userLimit);
        if (userLimitExpenseMap == null)
          continue;
        event = new Entry();
        event.setTitle(Amount.format(userLimitExpenseMap.getSum()));
        event.setStart(date);
        event.setAllDay(true);
        event.setColor(ENTRY_COLORS.get(userLimitExpenseMap.getUserLimit().getOrder()-1));
        event.setContrastColor("black");
        calendarEvents.add(event);
      }
    }
    return calendarEvents.stream();
  }
}
