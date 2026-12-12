package pl.kostro.expensesystem.ui.views.main;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.AppLayout.Section;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

public class MainDesign extends AppLayout {
  protected Div menuPartLayout = new Div();
  protected Span titleLabel = new Span();
  protected DrawerToggle showMenuButton = new DrawerToggle();
  protected Div menuItemsLayout = new Div();
  protected Span sheetLabel = new Span();
  protected VerticalLayout sheetLayout = new VerticalLayout();
  protected Span settingsLabel = new Span();
  protected Button addSheetButton = new Button();
  protected Button accountButton = new Button();
  protected Button logoutButton = new Button();

  public MainDesign() {
    setClassName("main-app-layout");
    setPrimarySection(Section.DRAWER);
    setDrawerOpened(true);
    titleLabel.setClassName("app-title");
    addToNavbar(showMenuButton, titleLabel);
    addToDrawer(createMenuPart());
  }

  private Div createMenuPart() {
    menuPartLayout.setClassName("valo-menu-part");
    menuPartLayout.add(createMenuItemsLayout());
    return menuPartLayout;
  }

  private Div createMenuItemsLayout() {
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
    VerticalLayout buttonLayout = new VerticalLayout();
    buttonLayout.setSpacing(false);
    buttonLayout.setMargin(false);
    buttonLayout.add(addSheetButton, accountButton, logoutButton);
    menuItemsLayout.add(sheetLabel, sheetLayout, settingsLabel, buttonLayout);
    return menuItemsLayout;
  }
}
