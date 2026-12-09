package pl.kostro.expensesystem.ui.views.table;

import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.data.provider.SortDirection;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.Grid.Column;
import com.vaadin.flow.component.grid.FooterRow;
import lombok.extern.slf4j.Slf4j;
import pl.kostro.expensesystem.AppCtxProvider;
import pl.kostro.expensesystem.model.entity.*;
import pl.kostro.expensesystem.utils.filter.Filter;
import pl.kostro.expensesystem.utils.msg.Msg;
import pl.kostro.expensesystem.utils.transform.service.ExpenseSheetTransformService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
public class TableView extends TableDesign {
  
  private final ExpenseSheetTransformService eshts;
  private final LocalDate date;
  private ExpenseSheetEntity expenseSheet;
  private final FooterRow footer = expenseGrid.prependFooterRow();
  private Column<ExpenseEntity> dateColumn;
  private Column<ExpenseEntity> categoryColumn;
  private Column<ExpenseEntity> formulaColumn;
  private Column<ExpenseEntity> valueColumn;
  private Column<ExpenseEntity> updateDateColumn;
  
  private final StreamResource exportData = new StreamResource((StreamResource.StreamSource) () -> Exporter.exportAsExcel(expenseGrid), "export.xls");
  private final FileDownloader excelFileDownloader = new FileDownloader(exportData);
  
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
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> newClicked = event -> expenseForm.edit(new ExpenseEntity());
  private final SelectionListener<ExpenseEntity> itemClicked = event -> {
    if (!expenseGrid.getSelectedItems().isEmpty())
      expenseForm.edit(expenseGrid.getSelectedItems().iterator().next());
    else
      expenseForm.setVisible(false);
  };
  private final NewItemProvider addComment = Optional::of;
  
  public TableView() {
    eshts = AppCtxProvider.getBean(ExpenseSheetTransformService.class);
    log.info("create");
    expenseSheet = VaadinSession.getCurrent().getAttribute(ExpenseSheetEntity.class);
    date = VaadinSession.getCurrent().getAttribute(LocalDate.class);
    
    excelFileDownloader.extend(exportButton);
    
    setLabels();
    fromDateField.setDateFormat("yyyy-MM-dd");
    toDateField.setDateFormat("yyyy-MM-dd");
    expenseGrid.setSelectionMode(Grid.SelectionMode.SINGLE);

    expenseForm.prepare(expenseSheet, this);
    
    fromDateField.setValue(date.withDayOfMonth(1));
    fromDateField.addValueChangeListener(this::filterChanged);
    toDateField.setValue(date.withDayOfMonth(date.lengthOfMonth()));
    toDateField.addValueChangeListener(this::filterChanged);
    categoryBox.setItemCaptionGenerator(CategoryEntity::getName);
    categoryBox.setItems(expenseSheet.getCategoryList());
    categoryBox.addValueChangeListener(this::filterChanged);
    userBox.setItemCaptionGenerator(item -> item.getUser().getName());
    userBox.setItems(expenseSheet.getUserLimitList());
    userBox.addValueChangeListener(this::filterChanged);
    formulaField.addValueChangeListener(this::filterChanged);
    commentBox.setNewItemProvider(addComment);
    commentBox.setItems(String::contains, eshts.getAllComments(expenseSheet));
    commentBox.addValueChangeListener(this::filterChanged);
    newExpenseButton.addClickListener(newClicked);
    expenseGrid.addSelectionListener(itemClicked);
    
    if (expenseSheet.getFilter() != null) {
      if (expenseSheet.getFilter().getCategories() != null
          && !expenseSheet.getFilter().getCategories().isEmpty())
        categoryBox.setSelectedItem(expenseSheet.getFilter().getCategories().get(0));
      if (expenseSheet.getFilter().getUsers() != null
          && !expenseSheet.getFilter().getUsers().isEmpty())
        userBox.setSelectedItem(eshts.getUserLimitForUser(expenseSheet.getFilter().getUsers().get(0), expenseSheet));
      if (expenseSheet.getFilter().getFormula() != null
          && !expenseSheet.getFilter().getFormula().isEmpty())
        formulaField.setValue(expenseSheet.getFilter().getFormula());
      if (expenseSheet.getFilter().getComment() != null
          && !expenseSheet.getFilter().getComment().isEmpty())
        commentBox.setSelectedItem(expenseSheet.getFilter().getComment());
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
    dateColumn = expenseGrid.addColumn(ExpenseEntity::getDate).setHeader(Msg.get("findPage.date")).setId("date");
    categoryColumn = expenseGrid.addColumn(item -> item.getCategory().getName()).setHeader(Msg.get("findPage.category")).setId("category");
    expenseGrid.addColumn(item -> item.getUser().getName()).setHeader(Msg.get("findPage.user")).setId("user");
    formulaColumn = expenseGrid.addColumn(ExpenseEntity::getFormula).setHeader(Msg.get("findPage.formula")).setId("formula");
    valueColumn = expenseGrid.addColumn(ExpenseEntity::getValue).setHeader(Msg.get("findPage.value")).setId("value");
    expenseGrid.addColumn(ExpenseEntity::getComment).setHeader(Msg.get("findPage.comment")).setId("comment");
    updateDateColumn = expenseGrid.addColumn(ExpenseEntity::getUpdateDate).setHeader(Msg.get("findPage.updateDate")).setId("updateDate");
    footer.getCell(dateColumn).setText(Msg.get("findPage.rows"));
    footer.getCell(formulaColumn).setText(Msg.get("findPage.sum"));
    exportButton.setText(Msg.get("findPage.export"));
  }
  
  public void refreshExpenses() {
    List<ExpenseEntity> expensesList = eshts.findAllExpenses(expenseSheet);
    expenseGrid.setItems(expensesList);
    footer.getCell(categoryColumn).setText(""+expensesList.size());
    footer.getCell(valueColumn).setHtml("<b>" + calcualteSum(expensesList) + "</b>");
    expenseGrid.sort(expenseGrid.getColumns().get(0), SortDirection.DESCENDING);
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
