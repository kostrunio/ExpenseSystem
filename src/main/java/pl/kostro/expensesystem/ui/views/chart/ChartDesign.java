package pl.kostro.expensesystem.ui.views.chart;

import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.checkbox.CheckboxGroupVariant;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.card.Card;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import pl.kostro.expensesystem.model.entity.CategoryEntity;
import pl.kostro.expensesystem.model.entity.UserLimitEntity;

public class ChartDesign extends VerticalLayout {
  protected VerticalLayout chartLayout = new VerticalLayout();
  protected VerticalLayout chartLayout2 = new VerticalLayout();
  protected CheckboxGroup<CategoryEntity> categoryCombo = new CheckboxGroup<>();
  protected CheckboxGroup<UserLimitEntity> userCombo = new CheckboxGroup<>();

  public ChartDesign() {
    chartLayout.setSizeFull();
    chartLayout.setSpacing(true);
    chartLayout.setMargin(false);
    chartLayout2.setSizeFull();
    chartLayout2.setSpacing(true);
    chartLayout2.setMargin(false);
    add(createSearchPanel(), chartLayout, chartLayout2);
  }

  private Component createSearchPanel() {
    Card panel = new Card();
    panel.setWidthFull();
    HorizontalLayout layout = new HorizontalLayout();
    layout.setWidthFull();
    categoryCombo.addThemeVariants(CheckboxGroupVariant.AURA_HORIZONTAL);
    userCombo.addThemeVariants(CheckboxGroupVariant.AURA_HORIZONTAL);
    layout.setSpacing(false);
    layout.setMargin(true);
    layout.add(categoryCombo, createUserComboLayout());
    layout.setFlexGrow(1, categoryCombo);
    panel.add(layout);
    return panel;
  }

  private Component createUserComboLayout() {
    VerticalLayout layout = new VerticalLayout();
    layout.setSpacing(true);
    layout.setMargin(false);
    layout.add(userCombo);
    return layout;
  }
}
