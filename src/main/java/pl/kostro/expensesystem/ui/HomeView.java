package pl.kostro.expensesystem.ui;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import pl.kostro.expensesystem.model.entity.RealUserEntity;
import pl.kostro.expensesystem.ui.views.login.LoginView;

@Route("")
public class HomeView extends Div implements BeforeEnterObserver {

  @Override
  public void beforeEnter(BeforeEnterEvent event) {
    RealUserEntity user = VaadinSession.getCurrent().getAttribute(RealUserEntity.class);
    if (user == null) {
      event.rerouteTo(LoginView.class);
    } else {
      event.rerouteTo("expenseSheet");
    }
  }
}
