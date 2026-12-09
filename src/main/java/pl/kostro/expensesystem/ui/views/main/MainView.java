package pl.kostro.expensesystem.ui.views.main;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.RouterLayout;
import lombok.extern.slf4j.Slf4j;
import pl.kostro.expensesystem.AppCtxProvider;
import pl.kostro.expensesystem.model.entity.ExpenseSheetEntity;
import pl.kostro.expensesystem.model.entity.RealUserEntity;
import pl.kostro.expensesystem.model.service.RealUserService;
import pl.kostro.expensesystem.ui.views.account.AccountView;
import pl.kostro.expensesystem.ui.views.expense.ExpenseView;
import pl.kostro.expensesystem.ui.views.settingsPage.AddSheetDialog;
import pl.kostro.expensesystem.utils.msg.Msg;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class MainView extends MainDesign implements RouterLayout {

  private final RealUserService rus;
  
  private static final String VALO_MENU_SELECTED = "selected";
  private static final String VALO_MENU_VISIBLE = "valo-menu-visible";

  private final Map<String, Button> viewButtons = new HashMap<>();

  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> showMenuClick = event -> {
    if (menuPartLayout.getClassNames().contains(VALO_MENU_VISIBLE)) {
      menuPartLayout.removeClassName(VALO_MENU_VISIBLE);
    } else {
      menuPartLayout.addClassName(VALO_MENU_VISIBLE);
    }
  };
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> addSheetClick = event -> new AddSheetDialog().open();
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> accountClick = event -> UI.getCurrent().navigate("account");
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> logoutClick = event -> {
    VaadinSession.getCurrent().getSession().invalidate();
    UI.getCurrent().getPage().reload();
  };

  public MainView() {
    rus = AppCtxProvider.getBean(RealUserService.class);
    log.info("create");
    setLabels();
    showMenuButton.addClickListener(showMenuClick);
    addSheetButton.addClickListener(addSheetClick);
    accountButton.addClickListener(accountClick);
    logoutButton.addClickListener(logoutClick);
    
    buildMenuItems();
    viewButtons.put(addSheetButton.getText(), addSheetButton);
    viewButtons.put(accountButton.getText(), accountButton);
    viewButtons.put(logoutButton.getText(), logoutButton);

  }

  @Override
  protected void onAttach(AttachEvent event) {
    super.onAttach(event);
    ComponentUtil.setData(event.getUI(), MainView.class, this);
  }

  public static MainView getCurrent() {
    return ComponentUtil.getData(UI.getCurrent(), MainView.class);
  }

  @Override
  public void showRouterLayoutContent(HasElement content) {
    ComponentUtil.setData(UI.getCurrent(), MainView.class, this);
    contentLayout.getElement().appendChild(content.getElement());
  }

  @Override
  public void removeRouterLayoutContent(HasElement content) {
    content.getElement().removeFromParent();
  }

  private void setLabels() {
    titleLabel.getElement().setProperty("innerHTML", Msg.get("menu.logo"));
    sheetLabel.setText(Msg.get("menu.sheets"));
    settingsLabel.setText(Msg.get("menu.settingsLabel"));
    addSheetButton.setText(Msg.get("menu.addSheet"));
    accountButton.setText(Msg.get("menu.account"));
    logoutButton.setText(Msg.get("menu.logout"));
  }

  public void refresh() {
    log.info("refresh");
    buildMenuItems();
  }

  private void buildMenuItems() {
    sheetLayout.removeAll();
    viewButtons.clear();
    RealUserEntity loggedUser = VaadinSession.getCurrent().getAttribute(RealUserEntity.class);
    rus.fetchExpenseSheetList(loggedUser);
    for (final ExpenseSheetEntity esh : loggedUser.getExpenseSheetList())
      createButton("expenseSheet/" + esh.getId(), esh.getName(), esh.equals(loggedUser.getDefaultExpenseSheet()));
  }

  private void createButton(final String name, String caption, boolean defaultExpense) {
    Button button = new Button(caption, event -> getUI().get().navigate(name));
//    button.setClassName(ValoTheme.MENU_ITEM);
    if (defaultExpense)
      button.setIcon(VaadinIcon.HOME.create());
    else
      button.setIcon(VaadinIcon.FILE_O.create());
    sheetLayout.add(button);
    viewButtons.put(name, button);
  }

  public void setActiveView(String viewName) {
    for (Button button : viewButtons.values()) {
      button.removeClassName(VALO_MENU_SELECTED);
    }
    Button selected = viewButtons.get(viewName);
    if (selected != null) {
      selected.addClassName(VALO_MENU_SELECTED);
    }
    menuPartLayout.removeClassName(VALO_MENU_VISIBLE);
  }

}
