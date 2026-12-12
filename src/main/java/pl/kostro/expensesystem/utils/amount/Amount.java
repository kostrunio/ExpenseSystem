package pl.kostro.expensesystem.utils.amount;

import com.vaadin.flow.component.UI;

import java.math.BigDecimal;
import java.text.NumberFormat;

/** Formats money amounts the same way everywhere in the UI. */
public final class Amount {

  private Amount() {
  }

  /** Formats a value with grouping and two decimals in the current UI locale; null gives an empty text. */
  public static String format(BigDecimal value) {
    if (value == null)
      return "";
    NumberFormat format = NumberFormat.getNumberInstance(UI.getCurrent().getLocale());
    format.setMinimumFractionDigits(2);
    format.setMaximumFractionDigits(2);
    return format.format(value);
  }

  /** Formats an amount the utils models give as text, such as "1310,72". */
  public static String format(String value) {
    return format(new BigDecimal(value.replace(',', '.')));
  }
}
