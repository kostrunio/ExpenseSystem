package pl.kostro.expensesystem.ui.components.datepicker;

import com.vaadin.flow.component.datepicker.DatePicker;

import java.time.DayOfWeek;
import java.time.Month;
import java.time.format.TextStyle;
import java.time.temporal.WeekFields;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

/** Creates DatePicker texts (months, weekdays, first day of week) for a given locale. */
public final class LocalizedDatePickerI18n {

  private LocalizedDatePickerI18n() {
  }

  public static DatePicker.DatePickerI18n create(Locale locale) {
    List<DayOfWeek> days = IntStream.range(0, 7).mapToObj(DayOfWeek.SUNDAY::plus).toList();
    return new DatePicker.DatePickerI18n()
        .setDateFormat("yyyy-MM-dd")
        .setMonthNames(Arrays.stream(Month.values())
            .map(month -> month.getDisplayName(TextStyle.FULL_STANDALONE, locale)).toList())
        .setWeekdays(days.stream()
            .map(day -> day.getDisplayName(TextStyle.FULL_STANDALONE, locale)).toList())
        .setWeekdaysShort(days.stream()
            .map(day -> day.getDisplayName(TextStyle.SHORT_STANDALONE, locale)).toList())
        .setFirstDayOfWeek(firstDayOfWeek(locale).getValue() % 7);
  }

  /** Falls back to Monday when the browser sends a language without a country, e.g. "pl". */
  private static DayOfWeek firstDayOfWeek(Locale locale) {
    return locale.getCountry().isEmpty() ? DayOfWeek.MONDAY : WeekFields.of(locale).getFirstDayOfWeek();
  }
}
