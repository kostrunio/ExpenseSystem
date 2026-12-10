package pl.kostro.expensesystem.ui.components.grid;

import com.vaadin.flow.component.grid.Grid;
import pl.kostro.expensesystem.model.entity.UserSummaryEntity;

public class UserSummaryGrid extends Grid<UserSummaryEntity> {

    public UserSummaryGrid() {
        setHeightFull();
        addColumn(UserSummaryEntity::getId).setSortable(true).setKey("id");
        addColumn(UserSummaryEntity::getDate).setSortable(true).setKey("date");
        addColumn(UserSummaryEntity::getLimit).setSortable(true).setKey("limit");
        addColumn(UserSummaryEntity::getSum).setSortable(true).setKey("sum");
    }
}
