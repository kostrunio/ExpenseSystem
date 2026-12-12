package pl.kostro.expensesystem.ui.components.grid;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Focusable;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.editor.EditorCloseListener;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.selection.SelectionListener;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.grid.editor.EditorOpenListener;
import com.vaadin.flow.component.grid.editor.EditorSaveListener;
import pl.kostro.expensesystem.AppCtxProvider;
import pl.kostro.expensesystem.model.entity.CategoryEntity;
import pl.kostro.expensesystem.model.entity.ExpenseSheetEntity;
import pl.kostro.expensesystem.model.service.CategoryService;
import pl.kostro.expensesystem.model.service.ExpenseSheetService;
import pl.kostro.expensesystem.ui.views.settingsPage.AddCategoryDialog;
import pl.kostro.expensesystem.ui.views.settingsPage.SettingsChangeListener;
import pl.kostro.expensesystem.utils.msg.Msg;

import java.math.BigDecimal;
import java.text.MessageFormat;

public class CategorySettingGrid extends Grid<CategoryEntity> implements SettingsChangeListener {

  private CategoryService cs;
  private ExpenseSheetService eshs;
  private ExpenseSheetEntity expenseSheet;
  
  private final Binder<CategoryEntity> binder = new Binder<>();

  private Button addCategoryButton;
  private Button moveUpCategoryButton;
  private Button moveDownCategoryButton;
  private Button deleteCategoryButton;
  
  private final SelectionListener<Grid<CategoryEntity>, CategoryEntity> itemSelected = event -> {
    moveUpCategoryButton.setEnabled(!event.getAllSelectedItems().isEmpty());
    moveDownCategoryButton.setEnabled(!event.getAllSelectedItems().isEmpty());
    deleteCategoryButton.setEnabled(!event.getAllSelectedItems().isEmpty());
  };
  private final EditorOpenListener<CategoryEntity> editorOpen = event -> binder.setBean(event.getItem());
  private final EditorCloseListener<CategoryEntity> saveCategory = event -> cs.save(event.getItem());
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> addCategoryClicked = event -> new AddCategoryDialog(CategorySettingGrid.this).open();
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> moveUpClicked = event -> {
    expenseSheet = eshs.moveCategoryUp(expenseSheet, getItem());
    refreshValues();
  };
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> moveDownClick = event -> {
    expenseSheet = eshs.moveCategoryDown(expenseSheet, getItem());
    refreshValues();
  };
  private final ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> deleteCategoryClick = event -> {
    ConfirmDialog dialog = new ConfirmDialog();
    dialog.setHeader(Msg.get("settingsPage.removeCategoryLabel"));
    dialog.setText(MessageFormat.format(Msg.get("settingsPage.removeCategoryQuestion"), getItem().getName()));
    dialog.setConfirmText(Msg.get("settingsPage.removeCategoryYes"));
    dialog.setConfirmButtonTheme("error primary");
    dialog.setCancelText(Msg.get("settingsPage.removeCategoryNo"));
    dialog.setCancelButtonTheme("primary");
    dialog.setCancelable(true);
    dialog.addConfirmListener(confirmEvent -> {
      CategoryEntity category = getItem();
      eshs.removeCategory(category, expenseSheet);
      cs.remove(category);
      refreshValues();
    });
    dialog.open();
  };

  public CategorySettingGrid() {
    cs = AppCtxProvider.getBean(CategoryService.class);
    eshs = AppCtxProvider.getBean(ExpenseSheetService.class);
    expenseSheet = VaadinSession.getCurrent().getAttribute(ExpenseSheetEntity.class);
    
    ComboBox<BigDecimal> multiplierField = new ComboBox<>();
    multiplierField.setRequired(false);
    multiplierField.setItems(new BigDecimal("-1"), new BigDecimal("1"));

    getEditor().setBinder(binder);
    binder.forField(multiplierField).bind(CategoryEntity::getMultiplier, CategoryEntity::setMultiplier);
    
    addColumn(CategoryEntity::getName)
      .setHeader(Msg.get("settingsPage.categoryName"));
    addColumn(CategoryEntity::getMultiplier)
      .setHeader(Msg.get("settingsPage.categoryMultiplier"))
      .setEditorComponent(multiplierField);

    addSelectionListener(itemSelected);

    getEditor().addOpenListener(editorOpen);
    getEditor().addCloseListener(saveCategory);

    addItemDoubleClickListener(e -> {
      getEditor().editItem(e.getItem());
      Component editorComponent = e.getColumn().getEditorComponent();
      if (editorComponent instanceof Focusable) {
        ((Focusable) editorComponent).focus();
      }
    });
  }

  public void setAddCategoryButton(Button button) {
    addCategoryButton = button;
    addCategoryButton.addClickListener(addCategoryClicked);
  }

  public void setMoveUpCategoryButton(Button button) {
    moveUpCategoryButton = button;
    moveUpCategoryButton.addClickListener(moveUpClicked);
  }

  public void setMoveDownCategoryButton(Button button) {
    moveDownCategoryButton = button;
    moveDownCategoryButton.addClickListener(moveDownClick);
  }

  public void setDeleteCategoryButton(Button button) {
    deleteCategoryButton = button;
    deleteCategoryButton.addClickListener(deleteCategoryClick);
  }

  @Override
  public void refreshValues() {
	  setItems(expenseSheet.getCategoryList());
  }

  private CategoryEntity getItem() {
    return getSelectedItems().iterator().next();
  }
}
