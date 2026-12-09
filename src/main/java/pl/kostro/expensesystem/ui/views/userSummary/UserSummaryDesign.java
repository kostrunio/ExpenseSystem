package pl.kostro.expensesystem.ui.views.userSummary;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.card.Card;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import pl.kostro.expensesystem.ui.components.grid.UserSummaryGrid;
import pl.kostro.expensesystem.model.entity.UserLimitEntity;

public class UserSummaryDesign extends VerticalLayout {
  protected Card actionPanel = new Card();
  protected HorizontalLayout actionsLayout = new HorizontalLayout();
  protected ComboBox<UserLimitEntity> userBox = new ComboBox<>();
  protected HorizontalLayout workingLayout = new HorizontalLayout();
  protected UserSummaryGrid userSummaryGrid = new UserSummaryGrid();

  public UserSummaryDesign() {
    setSizeFull();
    setMargin(false);
    add(createActionPanel(), createWorkingLayout());
  }

  private Component createActionPanel() {
    actionPanel.setSizeUndefined();
    actionsLayout.setWidth("100%");
    actionsLayout.setMargin(true);
    actionsLayout.add(userBox);
    actionPanel.add(actionsLayout);
    return actionPanel;
  }

  private Component createWorkingLayout() {
    workingLayout.setSizeFull();
    workingLayout.add(userSummaryGrid);
    return workingLayout;
  }
}
