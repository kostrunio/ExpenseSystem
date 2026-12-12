package pl.kostro.expensesystem.ui.views.chart;

import com.storedobject.chart.CategoryData;
import com.storedobject.chart.Data;
import com.storedobject.chart.DataType;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.HasValue.ValueChangeListener;
import com.storedobject.chart.LineChart;
import com.storedobject.chart.BarChart;
import com.storedobject.chart.RectangularCoordinate;
import com.storedobject.chart.SOChart;
import com.storedobject.chart.Size;
import com.storedobject.chart.XAxis;
import com.storedobject.chart.YAxis;
import com.vaadin.flow.server.VaadinSession;
import lombok.extern.slf4j.Slf4j;
import pl.kostro.expensesystem.AppCtxProvider;
import pl.kostro.expensesystem.model.entity.CategoryEntity;
import pl.kostro.expensesystem.model.entity.ExpenseSheetEntity;
import pl.kostro.expensesystem.model.entity.UserEntity;
import pl.kostro.expensesystem.model.entity.UserLimitEntity;
import pl.kostro.expensesystem.ui.components.grid.ChartGrid;
import pl.kostro.expensesystem.utils.calendar.CalendarUtils;
import pl.kostro.expensesystem.utils.filter.Filter;
import pl.kostro.expensesystem.utils.msg.Msg;
import pl.kostro.expensesystem.utils.transform.model.YearCategory;
import pl.kostro.expensesystem.utils.transform.model.YearValue;
import pl.kostro.expensesystem.utils.transform.service.ExpenseSheetTransformService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Slf4j
public class ChartView extends ChartDesign {

  private final ExpenseSheetTransformService eshts;
  private final ExpenseSheetEntity expenseSheet;
  private final ValueChangeListener<HasValue.ValueChangeEvent<Set<CategoryEntity>>> categoryChanged = event -> refreshFilter();
  private final ValueChangeListener<HasValue.ValueChangeEvent<Set<UserLimitEntity>>> userChanged = event -> refreshFilter();

  public ChartView() {
    eshts = AppCtxProvider.getBean(ExpenseSheetTransformService.class);
    log.info("create");
    expenseSheet = VaadinSession.getCurrent().getAttribute(ExpenseSheetEntity.class);
    expenseSheet.setFilter(null);
    setLabels();
    categoryCombo.addValueChangeListener(categoryChanged);
    categoryCombo.setItemLabelGenerator(CategoryEntity::getName);
    categoryCombo.setItems(expenseSheet.getCategoryList());
    userCombo.addValueChangeListener(userChanged);
    userCombo.setItems(expenseSheet.getUserLimitList());
    userCombo.setItemLabelGenerator(item -> item.getUser().getName());
    refreshFilter();
  }

  private void setLabels() {
    categoryCombo.setLabel(Msg.get("expense.category"));
    userCombo.setLabel(Msg.get("expense.user"));
  }

  private void refreshFilter() {
    String filterFormula = null;
    String filterComment = null;
    List<UserEntity> users = new ArrayList<>();
    Set<UserLimitEntity> setUserLimit = userCombo.getValue();
    for (UserLimitEntity userLimitEntity : setUserLimit) users.add(userLimitEntity.getUser());

    Set<CategoryEntity> setCategory = categoryCombo.getValue();
    List<CategoryEntity> categories = new ArrayList<>(setCategory);

    expenseSheet.setFilter(new Filter(categories, users, filterFormula, filterComment));
    showCharts();
  }

  private void showCharts() {
    chartLayout.removeAll();
    chartLayout2.removeAll();
    List<YearCategory> yearCategoryList = eshts.prepareYearCategoryList(expenseSheet);
    ChartGrid lineGrid = new ChartGrid(yearCategoryList);
    ChartGrid columnGrid = new ChartGrid(yearCategoryList);

    SOChart lineChart = new SOChart();

    XAxis xAxis1 = new XAxis(DataType.CATEGORY);
    xAxis1.setName("Miesiące");
    YAxis yAxis1 = new YAxis(DataType.NUMBER);
    yAxis1.setName("Wydatki");
    RectangularCoordinate rc1 = new RectangularCoordinate();
    rc1.addAxis(xAxis1, yAxis1);
    narrowSideMargins(rc1);

    SOChart columnChart = new SOChart();

    XAxis xAxis2 = new XAxis(DataType.CATEGORY);
    xAxis2.setName("Miesiące");
    YAxis yAxis2 = new YAxis(DataType.NUMBER);
    yAxis2.setName("Wydatki");
    RectangularCoordinate rc2 = new RectangularCoordinate();
    rc2.addAxis(xAxis2, yAxis2);
    narrowSideMargins(rc2);

    CategoryData lineMonths = new CategoryData(CalendarUtils.getMonthsName());
    CategoryData columnMonths = new CategoryData(CalendarUtils.getMonthsName());

    List<YearValue> lineGridData = new ArrayList<>();
    List<YearValue> columnGridData = new ArrayList<>();
    for (YearCategory yearCategory : yearCategoryList) {
      BigDecimal sum = new BigDecimal(0);
      List<BigDecimal> monthValues1 = new ArrayList<>();
      List<BigDecimal> monthValues2 = new ArrayList<>();
      Data lineValues = new Data();
      Data columnValues = new Data();
      for (int m = 0; m <= 11; m++) {
        BigDecimal value = yearCategory.getMonthValue(m);
        if (value != null) {
          sum = sum.add(value);
          monthValues1.add(sum);
          monthValues2.add(value);
          lineValues.add(sum);
          columnValues.add(value);
        }
      }

      LineChart lc = new LineChart(lineMonths, lineValues);
      lc.setName(yearCategory.getYear() + "");
      lc.plotOn(rc1);
      lineChart.add(lc);
      BarChart bc = new BarChart(columnMonths, columnValues);
      bc.setName(yearCategory.getYear() + "");
      bc.plotOn(rc2);
      columnChart.add(bc);
      lineGridData.add(new YearValue(yearCategory.getYear(), monthValues1));
      columnGridData.add(new YearValue(yearCategory.getYear(), monthValues2));
    }

    lineGrid.setItems(lineGridData);
    lineGrid.setAllRowsVisible(true);
    columnGrid.setItems(columnGridData);
    columnGrid.setAllRowsVisible(true);

    lineChart.setWidthFull();
    lineChart.setHeight("525px");
    chartLayout.add(lineChart);
    lineGrid.setWidthFull();
    chartLayout2.add(lineGrid);
    columnChart.setWidthFull();
    columnChart.setHeight("525px");
    chartLayout2.add(columnChart);
    columnGrid.setWidthFull();
    chartLayout2.add(columnGrid);
  }

  private static void narrowSideMargins(RectangularCoordinate rc) {
    rc.getPosition(true).setLeft(Size.pixels(60));
    rc.getPosition(true).setRight(Size.pixels(70));
  }
}
