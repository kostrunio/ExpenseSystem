package pl.kostro.expensesystem.ui.components.grid;

import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import pl.kostro.expensesystem.ui.components.Amount;
import pl.kostro.expensesystem.AppCtxProvider;
import pl.kostro.expensesystem.model.entity.CategoryEntity;
import pl.kostro.expensesystem.model.entity.ExpenseSheetEntity;
import pl.kostro.expensesystem.utils.msg.Msg;
import pl.kostro.expensesystem.utils.transform.model.CategoryExpense;
import pl.kostro.expensesystem.utils.transform.model.CategorySum;
import pl.kostro.expensesystem.utils.transform.service.ExpenseSheetTransformService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CategorySumGrid extends Grid<CategorySum> {
  
  private final ExpenseSheetTransformService eshts;
  
  private final ExpenseSheetEntity expenseSheet;

  public CategorySumGrid() {
    this.eshts = AppCtxProvider.getBean(ExpenseSheetTransformService.class);
    this.expenseSheet = VaadinSession.getCurrent().getAttribute(ExpenseSheetEntity.class);
    setAllRowsVisible(true);
    setSelectionMode(SelectionMode.NONE);
    addColumn(item -> item.getCategory().getName()).setHeader(Msg.get("categoryTable.category"));
    addColumn(item -> Amount.format(item.getSumString())).setHeader(Msg.get("categoryTable.sum")).setTextAlign(ColumnTextAlign.END);
    addThemeVariants(GridVariant.ROW_STRIPES);

  }
  
  public void fulfill() {
    List<CategorySum> values = new ArrayList<>();
    for (CategoryEntity category : expenseSheet.getCategoryList()) {
      CategoryExpense categoryExpense = eshts.getCategoryExpenseMap(expenseSheet, category);
      values.add(new CategorySum(category, categoryExpense != null ? categoryExpense.getSum() : new BigDecimal(0)));
    }
    setItems(values);
  }
}
