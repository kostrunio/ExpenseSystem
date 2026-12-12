package pl.kostro.expensesystem.ui.components.grid;

import java.util.List;

import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;

import pl.kostro.expensesystem.ui.components.Amount;
import pl.kostro.expensesystem.utils.msg.Msg;
import pl.kostro.expensesystem.utils.transform.model.YearValue;
import pl.kostro.expensesystem.utils.calendar.CalendarUtils;
import pl.kostro.expensesystem.utils.transform.model.YearCategory;

@SuppressWarnings("serial")
public class ChartGrid extends Grid<YearValue> {

  public ChartGrid(List<YearCategory> yearCategoryList) {
    addColumn(YearValue::getYear).setHeader(Msg.get("chart.year"));
    addColumn(item -> Amount.format(item.getJanuary())).setHeader(CalendarUtils.getMonthsName()[0]).setTextAlign(ColumnTextAlign.END);
    addColumn(item -> Amount.format(item.getFebruary())).setHeader(CalendarUtils.getMonthsName()[1]).setTextAlign(ColumnTextAlign.END);
    addColumn(item -> Amount.format(item.getMarch())).setHeader(CalendarUtils.getMonthsName()[2]).setTextAlign(ColumnTextAlign.END);
    addColumn(item -> Amount.format(item.getApril())).setHeader(CalendarUtils.getMonthsName()[3]).setTextAlign(ColumnTextAlign.END);
    addColumn(item -> Amount.format(item.getMay())).setHeader(CalendarUtils.getMonthsName()[4]).setTextAlign(ColumnTextAlign.END);
    addColumn(item -> Amount.format(item.getJune())).setHeader(CalendarUtils.getMonthsName()[5]).setTextAlign(ColumnTextAlign.END);
    addColumn(item -> Amount.format(item.getJuly())).setHeader(CalendarUtils.getMonthsName()[6]).setTextAlign(ColumnTextAlign.END);
    addColumn(item -> Amount.format(item.getAugust())).setHeader(CalendarUtils.getMonthsName()[7]).setTextAlign(ColumnTextAlign.END);
    addColumn(item -> Amount.format(item.getSeptember())).setHeader(CalendarUtils.getMonthsName()[8]).setTextAlign(ColumnTextAlign.END);
    addColumn(item -> Amount.format(item.getOctober())).setHeader(CalendarUtils.getMonthsName()[9]).setTextAlign(ColumnTextAlign.END);
    addColumn(item -> Amount.format(item.getNovember())).setHeader(CalendarUtils.getMonthsName()[10]).setTextAlign(ColumnTextAlign.END);
    addColumn(item -> Amount.format(item.getDecember())).setHeader(CalendarUtils.getMonthsName()[11]).setTextAlign(ColumnTextAlign.END);
  }
}
