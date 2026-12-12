package pl.kostro.expensesystem.ui.components.grid;

import java.util.List;

import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;

import pl.kostro.expensesystem.utils.msg.Msg;
import pl.kostro.expensesystem.utils.transform.model.YearValue;
import pl.kostro.expensesystem.utils.calendar.CalendarUtils;
import pl.kostro.expensesystem.utils.transform.model.YearCategory;

@SuppressWarnings("serial")
public class ChartGrid extends Grid<YearValue> {

  public ChartGrid(List<YearCategory> yearCategoryList) {
    addColumn(YearValue::getYear).setHeader(Msg.get("chart.year"));
    addColumn(YearValue::getJanuary).setHeader(CalendarUtils.getMonthsName()[0]).setTextAlign(ColumnTextAlign.END);
    addColumn(YearValue::getFebruary).setHeader(CalendarUtils.getMonthsName()[1]).setTextAlign(ColumnTextAlign.END);
    addColumn(YearValue::getMarch).setHeader(CalendarUtils.getMonthsName()[2]).setTextAlign(ColumnTextAlign.END);
    addColumn(YearValue::getApril).setHeader(CalendarUtils.getMonthsName()[3]).setTextAlign(ColumnTextAlign.END);
    addColumn(YearValue::getMay).setHeader(CalendarUtils.getMonthsName()[4]).setTextAlign(ColumnTextAlign.END);
    addColumn(YearValue::getJune).setHeader(CalendarUtils.getMonthsName()[5]).setTextAlign(ColumnTextAlign.END);
    addColumn(YearValue::getJuly).setHeader(CalendarUtils.getMonthsName()[6]).setTextAlign(ColumnTextAlign.END);
    addColumn(YearValue::getAugust).setHeader(CalendarUtils.getMonthsName()[7]).setTextAlign(ColumnTextAlign.END);
    addColumn(YearValue::getSeptember).setHeader(CalendarUtils.getMonthsName()[8]).setTextAlign(ColumnTextAlign.END);
    addColumn(YearValue::getOctober).setHeader(CalendarUtils.getMonthsName()[9]).setTextAlign(ColumnTextAlign.END);
    addColumn(YearValue::getNovember).setHeader(CalendarUtils.getMonthsName()[10]).setTextAlign(ColumnTextAlign.END);
    addColumn(YearValue::getDecember).setHeader(CalendarUtils.getMonthsName()[11]).setTextAlign(ColumnTextAlign.END);
  }
}
