package pl.kostro.expensesystem.ui.notification;

import java.math.BigDecimal;
import java.text.MessageFormat;

import pl.kostro.expensesystem.utils.msg.Msg;

import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;

public class ShowNotification {

  private static Notification createNotification(String title, String description) {
    Span titleText = new Span(title);
    titleText.addClassName("notification-title");
    Span descriptionText = new Span(description);
    descriptionText.addClassName("notification-description");
    Div content = new Div(titleText, descriptionText);
    content.addClassName("notification-content");
    return new Notification(content);
  }
  
  private static void setSuccessStyle(Notification notification) {
    notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    notification.addClassName("small");
    notification.setPosition(Position.BOTTOM_CENTER);
    notification.setDuration(2000);
    notification.open();
  }
  
  private static void setWarnStyle(Notification notification) {
    notification.addThemeVariants(NotificationVariant.LUMO_WARNING);
    notification.addClassName("small");
    notification.setPosition(Position.BOTTOM_CENTER);
    notification.setDuration(2000);
    notification.open();
  }
  
  private static void setErrorStyle(Notification notification) {
    notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    notification.addClassName("small");
    notification.setPosition(Position.BOTTOM_CENTER);
    notification.setDuration(5000);
    notification.open();
  }
  
  public static void registerOK() {
    setSuccessStyle(createNotification(
        Msg.get("notification.registerOK"), Msg.get("notification.registerUserOK")));
  }
  
  public static void registerProblem(String user) {
    setErrorStyle(createNotification(Msg.get("notification.registerUserProblem"),
        MessageFormat.format(Msg.get("notification.registerUserDesc"), user)));
  }
  
  public static void registerProblem() {
    setErrorStyle(createNotification(
        Msg.get("notification.registerProblem"), Msg.get("notification.registerDesc")));
  }

  public static void logonProblem() {
    setErrorStyle(createNotification(
        Msg.get("notification.logonProblem"), Msg.get("notification.logonDesc")));
  }
  
  public static void dbProblem(String msg) {
    setErrorStyle(createNotification(Msg.get("notification.dbProblem"),
        MessageFormat.format(Msg.get("notification.dbDesc"), msg)));
  }
  
  public static void changeSummary(String userName, BigDecimal actSum, BigDecimal newSum) {
    setWarnStyle(createNotification(Msg.get("notification.sum"),
        MessageFormat.format(Msg.get("notification.sumDesc"), userName, actSum, newSum)));
  }

  public static void fieldEmpty(String fieldName) {
    setErrorStyle(createNotification(Msg.get("notification.formProblem"),
        MessageFormat.format(Msg.get("notification.formDesc"), fieldName)));
  }

  public static void noSuchUser(String name) {
    setErrorStyle(createNotification(Msg.get("notification.noSuchUserProblem"),
        MessageFormat.format(Msg.get("notification.noSuchUserDesc"), name)));
  }

  public static void removeOwnerProblem() {
    setErrorStyle(createNotification(
        Msg.get("notification.removeOwnerProblem"), Msg.get("notification.removeOwnerDesc")));
  }

  public static void badSheetPassword() {
    setErrorStyle(createNotification(Msg.get("notification.badSheetPasswordProblem"),
        Msg.get("notification.badSheetPasswordDesc")));
  }

  public static void passwordProblem() {
    setErrorStyle(createNotification(
        Msg.get("notification.newSheetProblem"), Msg.get("notification.newSheetDesc")));
  }

  public static void changeEmailOK() {
    setSuccessStyle(createNotification(
        Msg.get("notification.changeOK"), Msg.get("notification.emailChangeOK")));
  }

  public static void changePasswordOK() {
    setSuccessStyle(createNotification(
        Msg.get("notification.changeOK"), Msg.get("notification.passwordChangeOK")));
  }
}
