package pl.kostro.expensesystem.ui.components.grid;

import com.vaadin.flow.component.grid.Grid;
import pl.kostro.expensesystem.model.entity.UserSummaryEntity;

public class UserSummaryGrid extends Grid<UserSummaryEntity> {

    public UserSummaryGrid() {
        setSizeFull();
        addColumn(UserSummaryEntity::getId).setSortable(true).setId("id");
        addColumn(UserSummaryEntity::getDate).setSortable(true).setId("date");
        addColumn(UserSummaryEntity::getLimit).setSortable(true).setId("limit");
        addColumn(UserSummaryEntity::getSum).setSortable(true).setId("sum");
    }
}
