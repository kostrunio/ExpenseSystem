package pl.kostro.expensesystem.ui.views.table;

import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.ComboBoxBase;
import com.vaadin.flow.data.selection.SelectionListener;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.data.provider.SortDirection;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.Grid.Column;
import com.vaadin.flow.component.grid.FooterRow;
import com.vaadin.flow.component.grid.GridSortOrder;
import lombok.extern.slf4j.Slf4j;
import java.util.Comparator;
import pl.kostro.expensesystem.ui.components.datepicker.LocalizedDatePickerI18n;
import pl.kostro.expensesystem.utils.amount.Amount;
import pl.kostro.expensesystem.AppCtxProvider;
import pl.kostro.expensesystem.model.entity.CategoryEntity;
import pl.kostro.expensesystem.model.entity.ExpenseEntity;
import pl.kostro.expensesystem.model.entity.ExpenseSheetEntity;
import pl.kostro.expensesystem.model.entity.UserEntity;
import pl.kostro.expensesystem.model.entity.UserLimitEntity;
import pl.kostro.expensesystem.utils.filter.Filter;
import pl.kostro.expensesystem.utils.msg.Msg;
import pl.kostro.expensesystem.utils.transform.service.ExpenseSheetTransformService;

import java.math.BigDecimal;
import java.text.Collator;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Slf4j
public class TableView extends TableDesign {

  private static final Comparator<String> POLISH_ORDER = Comparator.nullsFirst(Collator.getInstance(Locale.of("pl", "PL")));
  
  private ExpenseSheetTransformService eshts;
  private final LocalDate date;
  private ExpenseSheetEntity expenseSheet;
  private final FooterRow footer = expenseGrid.prependFooterRow();
  private Column<ExpenseEntity> dateColumn;
  private Column<ExpenseEntity> categoryColumn;
  private Column<ExpenseEntity> formulaColumn;
  private Column<ExpenseEntity> valueColumn;
  private Column<ExpenseEntity> updateDateColumn;
  
  private final StreamResource exportData = new StreamResource(
      "export.xls", () -> Exporter.exportAsExcel(eshts.findAllExpenses(expenseSheet)))
      .setContentType("application/vnd.ms-excel");

  private void filterChanged(HasValue.ValueChangeEvent<?> event) {
    UserEntity filterUser = null;
    if (userBox.getValue() instanceof UserLimitEntity) {
      filterUser = userBox.getValue().getUser();
    }
    List<CategoryEntity> categories = new ArrayList<>();
    categories.add(categoryBox.getValue());
    List<UserEntity> users = new ArrayList<>();
    users.add(filterUser);
    expenseSheet.setFilter(new Filter(
        fromDateField.getValue(),
        toDateField.getValue(),
        categories,
        users,
        formulaField.getValue(),
        commentBox.getValue()));
    refreshExpenses();
  }
  private final ComponentEventListener<ClickEvent<Button>> newClicked = event -> expenseForm.edit(new ExpenseEntity());
  private final SelectionListener<Grid<ExpenseEntity>, ExpenseEntity> itemClicked = event -> {
    if (!expenseGrid.getSelectedItems().isEmpty())
      expenseForm.edit(expenseGrid.getSelectedItems().iterator().next());
    else
      expenseForm.setVisible(false);
  };
  private final ComponentEventListener<ComboBoxBase.CustomValueSetEvent<ComboBox<String>>> addComment = event -> commentBox.setValue(event.getDetail());

  public TableView() {
    eshts = AppCtxProvider.getBean(ExpenseSheetTransformService.class);
    log.info("create");
    expenseSheet = VaadinSession.getCurrent().getAttribute(ExpenseSheetEntity.class);
    date = VaadinSession.getCurrent().getAttribute(LocalDate.class);

    exportLink.setHref(exportData);
    exportLink.getElement().setAttribute("download", true);
    
    setLabels();
    fromDateField.setI18n(LocalizedDatePickerI18n.create(UI.getCurrent().getLocale()));
    toDateField.setI18n(LocalizedDatePickerI18n.create(UI.getCurrent().getLocale()));
    expenseGrid.setSelectionMode(Grid.SelectionMode.SINGLE);

    expenseForm.prepare(expenseSheet, this);
    
    fromDateField.setValue(date.withDayOfMonth(1));
    fromDateField.addValueChangeListener(this::filterChanged);
    toDateField.setValue(date.withDayOfMonth(date.lengthOfMonth()));
    toDateField.addValueChangeListener(this::filterChanged);
    categoryBox.setItemLabelGenerator(CategoryEntity::getName);
    categoryBox.setItems(expenseSheet.getCategoryList());
    categoryBox.addValueChangeListener(this::filterChanged);
    userBox.setItemLabelGenerator(item -> item.getUser().getName());
    userBox.setItems(expenseSheet.getUserLimitList());
    userBox.addValueChangeListener(this::filterChanged);
    formulaField.addValueChangeListener(this::filterChanged);
    commentBox.setRequired(false);
    commentBox.setAllowCustomValue(true);
    commentBox.addCustomValueSetListener(addComment);
    commentBox.setItems(String::contains, eshts.getAllComments(expenseSheet));
    commentBox.addValueChangeListener(this::filterChanged);
    newExpenseButton.addClickListener(newClicked);
    expenseGrid.addSelectionListener(itemClicked);
    
    if (expenseSheet.getFilter() != null) {
      if (expenseSheet.getFilter().getCategories() != null
          && !expenseSheet.getFilter().getCategories().isEmpty())
        categoryBox.setValue(expenseSheet.getFilter().getCategories().get(0));
      if (expenseSheet.getFilter().getUsers() != null
          && !expenseSheet.getFilter().getUsers().isEmpty())
        userBox.setValue(eshts.getUserLimitForUser(expenseSheet.getFilter().getUsers().get(0), expenseSheet));
      if (expenseSheet.getFilter().getFormula() != null
          && !expenseSheet.getFilter().getFormula().isEmpty())
        formulaField.setValue(expenseSheet.getFilter().getFormula());
      if (expenseSheet.getFilter().getComment() != null
          && !expenseSheet.getFilter().getComment().isEmpty())
        commentBox.setValue(expenseSheet.getFilter().getComment());
      expenseSheet.getFilter().setDateFrom(fromDateField.getValue());
      expenseSheet.getFilter().setDateTo(toDateField.getValue());
    } else
      expenseSheet.setFilter(new Filter(
        fromDateField.getValue(),
        toDateField.getValue(),
        null,
        null,
        null,
        null));

    refreshExpenses();
  }
  
  private void setLabels() {
    fromDateField.setLabel(Msg.get("findPage.dateFrom"));
    toDateField.setLabel(Msg.get("findPage.dateTo"));
    categoryBox.setLabel(Msg.get("findPage.category"));
    userBox.setLabel(Msg.get("findPage.user"));
    formulaField.setLabel(Msg.get("findPage.formula"));
    commentBox.setLabel(Msg.get("findPage.comment"));
    newExpenseButton.setText(Msg.get("findPage.add"));
    dateColumn = expenseGrid.addColumn(ExpenseEntity::getDate).setSortable(true).setHeader(Msg.get("findPage.date"));
    dateColumn.setId("date");
    categoryColumn = expenseGrid.addColumn(item -> item.getCategory().getName()).setComparator(Comparator.comparing(item -> item.getCategory().getName(), POLISH_ORDER)).setHeader(Msg.get("findPage.category"));
    categoryColumn.setId("category");
    expenseGrid.addColumn(item -> item.getUser().getName()).setComparator(Comparator.comparing(item -> item.getUser().getName(), POLISH_ORDER)).setHeader(Msg.get("findPage.user")).setId("user");
    formulaColumn = expenseGrid.addColumn(ExpenseEntity::getFormula).setHeader(Msg.get("findPage.formula"));
    formulaColumn.setId("formula");
    valueColumn = expenseGrid.addColumn(item -> Amount.format(item.getValue())).setComparator(Comparator.comparing(ExpenseEntity::getValue)).setHeader(Msg.get("findPage.value"));
    valueColumn.setId("value");
    valueColumn.setTextAlign(ColumnTextAlign.END);
    expenseGrid.addColumn(ExpenseEntity::getComment).setComparator(Comparator.comparing(ExpenseEntity::getComment, POLISH_ORDER)).setHeader(Msg.get("findPage.comment")).setId("comment");
    updateDateColumn = expenseGrid.addColumn(ExpenseEntity::getUpdateDate).setSortable(true).setHeader(Msg.get("findPage.updateDate"));
    updateDateColumn.setId("updateDate");
    footer.getCell(dateColumn).setText(Msg.get("findPage.rows"));
    footer.getCell(formulaColumn).setText(Msg.get("findPage.sum"));
    exportButton.setText(Msg.get("findPage.export"));
  }
  
  public void refreshExpenses() {
    List<ExpenseEntity> expensesList = eshts.findAllExpenses(expenseSheet);
    expenseGrid.setItems(expensesList);
    footer.getCell(categoryColumn).setText(""+expensesList.size());
    footer.getCell(valueColumn).setComponent(new Html("<b>" + Amount.format(calcualteSum(expensesList)) + "</b>"));
    expenseGrid.sort(List.of(new GridSortOrder<>(dateColumn, SortDirection.DESCENDING)));
    expenseForm.setVisible(false);
  }

  private BigDecimal calcualteSum(List<ExpenseEntity> expensesList) {
    BigDecimal result = new BigDecimal(0);
    for(ExpenseEntity exp : expensesList) {
      try {
        result = result.add(exp.getValue());
      } catch (Exception e) {
        log.error("calcualteSum: Problem "+ e.getMessage() + " with " + exp.getId());
      }
    }
    return result;
  }
}
