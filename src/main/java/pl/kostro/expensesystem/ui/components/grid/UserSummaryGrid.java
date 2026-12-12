package pl.kostro.expensesystem.ui.components.grid;

import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import java.util.Comparator;
import pl.kostro.expensesystem.ui.components.Amount;
import pl.kostro.expensesystem.model.entity.UserSummaryEntity;

public class UserSummaryGrid extends Grid<UserSummaryEntity> {

    public UserSummaryGrid() {
        setHeightFull();
        addColumn(UserSummaryEntity::getId).setSortable(true).setKey("id");
        addColumn(UserSummaryEntity::getDate).setSortable(true).setKey("date");
        addColumn(item -> Amount.format(item.getLimit())).setComparator(Comparator.comparing(UserSummaryEntity::getLimit)).setKey("limit").setTextAlign(ColumnTextAlign.END);
        addColumn(item -> Amount.format(item.getSum())).setComparator(Comparator.comparing(UserSummaryEntity::getSum)).setKey("sum").setTextAlign(ColumnTextAlign.END);
    }
}
