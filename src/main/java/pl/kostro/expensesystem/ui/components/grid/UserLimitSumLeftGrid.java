package pl.kostro.expensesystem.ui.components.grid;

import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import pl.kostro.expensesystem.ui.components.Amount;
import pl.kostro.expensesystem.AppCtxProvider;
import pl.kostro.expensesystem.model.entity.ExpenseSheetEntity;
import pl.kostro.expensesystem.model.entity.UserLimitEntity;
import pl.kostro.expensesystem.model.service.UserLimitService;
import pl.kostro.expensesystem.model.service.UserSummaryService;
import pl.kostro.expensesystem.utils.msg.Msg;
import pl.kostro.expensesystem.utils.transform.model.UserLimitSumLeft;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class UserLimitSumLeftGrid extends Grid<UserLimitSumLeft> {
  
  private final UserSummaryService uss;
  private final UserLimitService uls;
  private final ExpenseSheetEntity expenseSheet;

  public UserLimitSumLeftGrid() {
    this.uss = AppCtxProvider.getBean(UserSummaryService.class);
    this.uls = AppCtxProvider.getBean(UserLimitService.class);
    this.expenseSheet = VaadinSession.getCurrent().getAttribute(ExpenseSheetEntity.class);
    setAllRowsVisible(true);
    setSelectionMode(SelectionMode.NONE);
    addColumn(item -> item.getUserLimit().getUser().getName()).setHeader(Msg.get("userLimitTable.user"));
    addColumn(item -> Amount.format(item.getSumString())).setHeader(Msg.get("userLimitTable.sum")).setTextAlign(ColumnTextAlign.END);
    addColumn(item -> Amount.format(item.getLeftString())).setHeader(Msg.get("userLimitTable.left")).setTextAlign(ColumnTextAlign.END);
    addThemeVariants(GridVariant.ROW_STRIPES);

  }
  
  public void fulfill(LocalDate date) {
    List<UserLimitSumLeft> values = new ArrayList<>();
    for (UserLimitEntity userLimit : expenseSheet.getUserLimitList()) {
      BigDecimal actSum;
      if (expenseSheet.getUserLimitExpenseMap().get(userLimit) != null)
        actSum = expenseSheet.getUserLimitExpenseMap().get(userLimit).getSum();
      else
        actSum = new BigDecimal(0);
      if (userLimit.isContinuousSummary()) {
        uls.fetchUserSummaryList(userLimit);
        values.add(new UserLimitSumLeft(userLimit, actSum, uss.calculateSum(userLimit, date)));
      } else {
        values.add(new UserLimitSumLeft(userLimit, actSum, userLimit.getLimit().subtract(actSum)));
      }
    }
    setItems(values);
  }
}
