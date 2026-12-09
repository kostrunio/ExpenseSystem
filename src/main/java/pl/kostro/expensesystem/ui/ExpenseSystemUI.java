package pl.kostro.expensesystem.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.VaadinServiceInitListener;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.google.common.eventbus.EventBus;
import com.google.common.eventbus.SubscriberExceptionContext;
import com.google.common.eventbus.SubscriberExceptionHandler;
import lombok.extern.slf4j.Slf4j;
import pl.kostro.expensesystem.model.entity.RealUserEntity;
import pl.kostro.expensesystem.ui.views.login.LoginView;

import java.util.Locale;
import java.util.TimeZone;

@Slf4j
@SpringComponent
public class ExpenseSystemUI implements VaadinServiceInitListener, SubscriberExceptionHandler {

  private static final String REDIRECT_AFTER_LOGIN = ExpenseSystemUI.class.getName() + ".redirectAfterLogin";
  @Override
  public void serviceInit(ServiceInitEvent initEvent) {
    initEvent.getSource().addUIInitListener(uiInitEvent -> {
      UI ui = uiInitEvent.getUI();
      ComponentUtil.setData(ui, EventBus.class, new EventBus(new ExpenseSystemUI()));
      ui.addBeforeEnterListener(event -> {
        log.info("Navigation requested: {}", event.getLocation().getPathWithQueryParameters());
        Locale.setDefault(ui.getLocale());
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Warsaw"));

        String path = event.getLocation().getPath();
        RealUserEntity user = VaadinSession.getCurrent().getAttribute(RealUserEntity.class);
        if (user == null && !"login".equals(path)) {
          VaadinSession.getCurrent().setAttribute(
              REDIRECT_AFTER_LOGIN, event.getLocation().getPathWithQueryParameters());
          event.rerouteTo(LoginView.class);
        } else if (user != null && "login".equals(path)) {
          event.rerouteTo("");
        }
      });
    });
  }

  public static void navigateAfterLogin() {
    VaadinSession session = VaadinSession.getCurrent();
    String target = (String) session.getAttribute(REDIRECT_AFTER_LOGIN);
    session.setAttribute(REDIRECT_AFTER_LOGIN, null);
    UI.getCurrent().navigate(target == null || target.isBlank() || "login".equals(target) ? "" : target);
  }

  public static void postEvent(Object event) {
    getEventBus().post(event);
  }

  public static void registerEventListener(Object listener) {
    getEventBus().register(listener);
  }

  public static void unregisterEventListener(Object listener) {
    getEventBus().unregister(listener);
  }

  private static EventBus getEventBus() {
    UI ui = UI.getCurrent();
    EventBus eventBus = ui == null ? null : ComponentUtil.getData(ui, EventBus.class);
    if (eventBus == null) {
      throw new IllegalStateException("No event bus is initialized for the current UI");
    }
    return eventBus;
  }

  @Override
  public void handleException(Throwable exception, SubscriberExceptionContext context) {
    log.error("Error while dispatching application event", exception);
  }
}
