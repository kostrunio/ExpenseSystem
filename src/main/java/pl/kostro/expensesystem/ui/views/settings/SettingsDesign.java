package pl.kostro.expensesystem.ui.views.settings;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.card.Card;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import pl.kostro.expensesystem.ui.components.grid.CategorySettingGrid;
import pl.kostro.expensesystem.ui.components.grid.RealUserLimitSettingGrid;
import pl.kostro.expensesystem.ui.components.grid.UserLimitSettingGrid;

public class SettingsDesign extends VerticalLayout {
  protected HorizontalLayout headerLayout = new HorizontalLayout();
  protected Span titleLabel = new Span();
  protected HorizontalLayout toolsLayout = new HorizontalLayout();
  protected Button editButton = new Button();
  protected Button passwordButton = new Button();
  protected Button removeButton = new Button();
  protected HorizontalLayout gridLayout = new HorizontalLayout();
  protected Card categoryPanel = new Card();
  protected VerticalLayout categoryLayout = new VerticalLayout();
  protected CategorySettingGrid categoryGrid = new CategorySettingGrid();
  protected HorizontalLayout categoryButtonLayout = new HorizontalLayout();
  protected Button addCategoryButton = new Button();
  protected Button moveUpCategoryButton = new Button();
  protected Button moveDownCategoryButton = new Button();
  protected Button deleteCategoryButton = new Button();
  protected Card realUserPanel = new Card();
  protected VerticalLayout realUserLayout = new VerticalLayout();
  protected RealUserLimitSettingGrid realUserGrid = new RealUserLimitSettingGrid();
  protected HorizontalLayout realUserButtonLayout = new HorizontalLayout();
  protected Button addRealUserButton = new Button();
  protected Button deleteRealUserButton = new Button();
  protected Card userPanel = new Card();
  protected VerticalLayout userLayout = new VerticalLayout();
  protected UserLimitSettingGrid userGrid = new UserLimitSettingGrid();
  protected HorizontalLayout userButtonLayout = new HorizontalLayout();
  protected Button addUserButton = new Button();
  protected Button deleteUserButton = new Button();
  protected Button backButton = new Button();

  public SettingsDesign() {
    setSpacing(false);
    setSizeFull();
    setMargin(false);
    backButton.addThemeVariants(ButtonVariant.PRIMARY);
    add(createHeaderLayout(), createGridLayout(), backButton);
  }

  private Component createHeaderLayout() {
    titleLabel.addClassName("h1");
    titleLabel.addClassName("no-margin");
    headerLayout.add(titleLabel, createToolsLayout());
    return headerLayout;
  }

  private Component createToolsLayout() {
    editButton.setIcon(VaadinIcon.EDIT.create());
    editButton.setClassName("icon-only borderless");
    passwordButton.setIcon(VaadinIcon.LOCK.create());
    passwordButton.setClassName("icon-only borderless");
    removeButton.setIcon(VaadinIcon.TRASH.create());
    removeButton.setClassName("icon-only borderless");
    toolsLayout.add(editButton, passwordButton, removeButton);
    return toolsLayout;
  }

  private Component createGridLayout() {
    gridLayout.setSizeFull();
    gridLayout.addClassName("settings-grid-layout");
    gridLayout.add(createCategoryPanel(), createRealUserPanel(), createUserPanel());
    return gridLayout;
  }

  private Component createCategoryPanel() {
    categoryPanel.setWidth("33%");
    categoryPanel.setHeightFull();
    categoryLayout.setSizeFull();
    categoryLayout.add(createCategoryGrid(), createCategoryButtonLayout());
    categoryPanel.add(categoryLayout);
    return categoryPanel;
  }

  private Component createCategoryGrid() {
    categoryGrid.setSizeFull();
    return categoryGrid;
  }

  private Component createCategoryButtonLayout() {
    categoryButtonLayout.setWidthFull();
    addCategoryButton.setIcon(VaadinIcon.PLUS.create());
    addCategoryButton.setClassName("icon-only borderless");
    moveUpCategoryButton.setIcon(VaadinIcon.ARROW_UP.create());
    moveUpCategoryButton.setClassName("icon-only borderless");
    moveDownCategoryButton.setIcon(VaadinIcon.ARROW_DOWN.create());
    moveDownCategoryButton.setClassName("icon-only borderless");
    deleteCategoryButton.setIcon(VaadinIcon.MINUS.create());
    deleteCategoryButton.setClassName("icon-only borderless");
    categoryButtonLayout.add(addCategoryButton, moveUpCategoryButton, moveDownCategoryButton, deleteCategoryButton);
    return categoryButtonLayout;
  }

  private Component createRealUserPanel() {
    realUserPanel.setWidth("33%");
    realUserPanel.setHeightFull();
    realUserLayout.setSizeFull();
    realUserLayout.add(createRealUserGrid(), createRealUserButtonLayout());
    realUserPanel.add(realUserLayout);
    return realUserPanel;
  }

  private Component createRealUserGrid() {
    realUserGrid.setSizeFull();
    return realUserGrid;
  }

  private Component createRealUserButtonLayout() {
    realUserButtonLayout.setWidthFull();
    addRealUserButton.setIcon(VaadinIcon.PLUS.create());
    addRealUserButton.setClassName("icon-only borderless");
    deleteRealUserButton.setIcon(VaadinIcon.MINUS.create());
    deleteRealUserButton.setClassName("icon-only borderless");
    realUserButtonLayout.add(addRealUserButton, deleteRealUserButton);
    return realUserButtonLayout;
  }

  private Component createUserPanel() {
    userPanel.setWidth("33%");
    userPanel.setHeightFull();
    userLayout.setSizeFull();
    userLayout.add(createUserGrid(), createUserButtonLayout());
    userPanel.add(userLayout);
    return userPanel;
  }

  private Component createUserGrid() {
    userGrid.setSizeFull();
    return userGrid;
  }

  private Component createUserButtonLayout() {
    userButtonLayout.setWidthFull();
    addUserButton.setIcon(VaadinIcon.PLUS.create());
    addUserButton.setClassName("icon-only borderless");
    deleteUserButton.setIcon(VaadinIcon.MINUS.create());
    deleteUserButton.setClassName("icon-only borderless");
    userButtonLayout.add(addUserButton, deleteUserButton);
    return userButtonLayout;
  }
}
