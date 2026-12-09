package pl.kostro.expensesystem.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinRequest;
import com.vaadin.flow.theme.Theme;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.router.PageTitle;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import pl.kostro.expensesystem.model.entity.RealUserEntity;
import pl.kostro.expensesystem.ui.event.ExpenseSystemEventBus;
import pl.kostro.expensesystem.ui.views.login.LoginView;
import pl.kostro.expensesystem.ui.views.main.MainView;

import java.util.Locale;
import java.util.TimeZone;

@Slf4j
@PageTitle("Expense System Application")
@Theme("expensesystem")
public class ExpenseSystemUI extends UI {

  private final ExpenseSystemEventBus expenseEventbus = new ExpenseSystemEventBus();
  @Getter
  @Setter
  private MainView mainView;

  @Override
  public void doInit(VaadinRequest request, int uiId, String appId) {
    log.info("New session start: {}", request.getLocale());
    Locale.setDefault(request.getLocale());
    TimeZone.setDefault(TimeZone.getTimeZone("Europe/Warsaw"));
//    Responsive.makeResponsive(this);
    updateContent();
    
/*    Page.getCurrent().addBrowserWindowResizeListener(
            (BrowserWindowResizeListener) event -> {
              log.debug("new width: " + event.getWidth());
              ExpenseSystemEventBus.post(new BrowserResizeEvent());
            });*/
  }

  public void updateContent() {
    RealUserEntity user = VaadinSession.getCurrent().getAttribute(RealUserEntity.class);
    UI ui = UI.getCurrent();
    if (user != null) {
      ui.removeAll();
      ui.add(new MainView());
      ui.navigate(ui.getInternals().getActiveViewLocation().getPathWithQueryParameters());
    } else {
      ui.removeAll();
      ui.add(new LoginView());
    }
  }

  public static ExpenseSystemEventBus getExpenseEventbus() {
    return ((ExpenseSystemUI) getCurrent()).expenseEventbus;
  }

}
