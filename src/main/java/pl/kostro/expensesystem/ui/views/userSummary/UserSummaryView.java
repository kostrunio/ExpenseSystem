package pl.kostro.expensesystem.ui.views.userSummary;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Focusable;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.grid.editor.EditorOpenListener;
import com.vaadin.flow.component.grid.editor.EditorSaveListener;
import lombok.extern.slf4j.Slf4j;
import pl.kostro.expensesystem.AppCtxProvider;
import pl.kostro.expensesystem.model.entity.ExpenseSheetEntity;
import pl.kostro.expensesystem.model.entity.UserLimitEntity;
import pl.kostro.expensesystem.model.entity.UserSummaryEntity;
import pl.kostro.expensesystem.model.service.UserSummaryService;
import pl.kostro.expensesystem.utils.msg.Msg;

import java.math.BigDecimal;

@Slf4j
public class UserSummaryView extends UserSummaryDesign {

  private UserSummaryService uss;
  private ExpenseSheetEntity expenseSheet;

  private final Binder<UserSummaryEntity> binder = new Binder<>();
  private final TextField limitField = new TextField();
  private final TextField sumField = new TextField();

  private final HasValue.ValueChangeListener<HasValue.ValueChangeEvent<UserLimitEntity>> userChanged = event -> {
    if (event.getValue() != null) {
      userSummaryGrid.setItems(expenseSheet.getUserLimitList().parallelStream()
          .filter(userLimit -> userLimit.equals(event.getValue()))
          .flatMap(userLimit -> userLimit.getUserSummaryList().stream())
          .toList());
    } else {
      userSummaryGrid.setItems(expenseSheet.getUserLimitList().parallelStream()
          .flatMap(userLimit -> userLimit.getUserSummaryList().stream())
          .toList());
    }
  };
  private final EditorOpenListener<UserSummaryEntity> editorOpen = event -> binder.setBean(event.getItem());
  private final EditorSaveListener<UserSummaryEntity> saveUserLimit = event -> uss.merge(event.getItem());

  public UserSummaryView() {
    uss = AppCtxProvider.getBean(UserSummaryService.class);
    log.info("create");
    setLabels();
    expenseSheet = VaadinSession.getCurrent().getAttribute(ExpenseSheetEntity.class);
    userBox.setItems(expenseSheet.getUserLimitList());
    userBox.addValueChangeListener(userChanged);

    userSummaryGrid.getEditor().setBinder(binder);
    Binder.Binding<UserSummaryEntity, String> limitBinder = binder.forField(limitField)
        .bind(userSummary -> userSummary.getLimit().toString(), (userSummary, value) -> userSummary.setLimit(new BigDecimal(value.replaceAll(",", "."))));
    Binder.Binding<UserSummaryEntity, String> sumBinder = binder.forField(sumField)
        .bind(userSummary -> userSummary.getSum()+"", (userLimit, value) -> userLimit.setSum(new BigDecimal(value.replaceAll(",", "."))));

    userSummaryGrid.getColumnByKey("limit").setEditorComponent(limitField);
    userSummaryGrid.getColumnByKey("sum").setEditorComponent(sumField);
    userSummaryGrid.getEditor().addOpenListener(editorOpen);
    userSummaryGrid.getEditor().addSaveListener(saveUserLimit);
    userSummaryGrid.setItems(expenseSheet.getUserLimitList().stream()
        .flatMap(userLimit -> userLimit.getUserSummaryList().stream())
        .toList());

    userSummaryGrid.addItemDoubleClickListener(e -> {
      userSummaryGrid.getEditor().editItem(e.getItem());
      Component editorComponent = e.getColumn().getEditorComponent();
      if (editorComponent instanceof Focusable) {
        ((Focusable) editorComponent).focus();
      }
    });
  }

  private void setLabels() {
    userBox.setLabel(Msg.get("userSummary.user"));
    userBox.setItemLabelGenerator(item -> item.getUser().getName());
    userSummaryGrid.getColumnByKey("id").setHeader(Msg.get("userSummary.id"));
    userSummaryGrid.getColumnByKey("date").setHeader(Msg.get("userSummary.date"));
    userSummaryGrid.getColumnByKey("limit").setHeader(Msg.get("userSummary.limit"));
    userSummaryGrid.getColumnByKey("sum").setHeader(Msg.get("userSummary.sum"));
  }
}
