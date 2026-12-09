package pl.kostro.expensesystem.ui.views.main;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

public class MainDesign extends HorizontalLayout {
  protected Div menuPartLayout = new Div();
  protected HorizontalLayout menuTitleLayout = new HorizontalLayout();
  protected Span titleLabel = new Span();
  protected Button showMenuButton = new Button();
  protected Div menuItemsLayout = new Div();
  protected Span sheetLabel = new Span();
  protected VerticalLayout sheetLayout = new VerticalLayout();
  protected Span settingsLabel = new Span();
  protected Button addSheetButton = new Button();
  protected Button accountButton = new Button();
  protected Button logoutButton = new Button();
  protected VerticalLayout contentLayout = new VerticalLayout();

  public MainDesign() {
    setClassName("valo-menu-responsive");
    setSpacing(false);
    setSizeFull();
    contentLayout.setSizeFull();
    contentLayout.setSpacing(false);
    contentLayout.setMargin(false);
    add(createCssLayout(), contentLayout);
    setFlexGrow(1, contentLayout);
  }

  private Component createCssLayout() {
    Div layout = new Div();
    layout.setClassName("valo-menu");
    layout.add(createMenuPart());
    return layout;
  }

  private Component createMenuPart() {
    menuPartLayout.setClassName("valo-menu-part");
    showMenuButton.setIcon(VaadinIcon.MENU.create());
    showMenuButton.setClassName("primary small valo-menu-toggle");
    menuPartLayout.add(createMenuTitleLayout(), showMenuButton, createMenuItemsLayout());
    return menuPartLayout;
  }

  private Component createMenuTitleLayout() {
    menuTitleLayout.setClassName("valo-menu-title");
    menuTitleLayout.setWidth("100%");
    titleLabel.getElement().setProperty("innerHTML", "<strong>Expense</strong> Application");
    menuTitleLayout.add(titleLabel);
    menuTitleLayout.setVerticalComponentAlignment(Alignment.CENTER, titleLabel);
    return menuTitleLayout;
  }

  private Component createMenuItemsLayout() {
    menuItemsLayout.setClassName("valo-menuitems");
    sheetLabel.setClassName("valo-menu-subtitle");
    sheetLayout.setSpacing(false);
    sheetLayout.setMargin(false);
    settingsLabel.setClassName("valo-menu-subtitle");
    addSheetButton.setIcon(VaadinIcon.FILE_ADD.create());
    addSheetButton.setClassName("valo-menu-item");
    accountButton.setIcon(VaadinIcon.AUTOMATION.create());
    accountButton.setClassName("valo-menu-item");
    logoutButton.setIcon(VaadinIcon.SIGN_OUT.create());
    logoutButton.setClassName("valo-menu-item");
    menuItemsLayout.add(sheetLabel, sheetLayout, settingsLabel, addSheetButton, accountButton, logoutButton);
    return menuItemsLayout;
  }
}
