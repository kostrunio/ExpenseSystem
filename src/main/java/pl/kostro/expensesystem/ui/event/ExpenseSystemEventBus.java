package pl.kostro.expensesystem.ui.event;

import pl.kostro.expensesystem.ui.ExpenseSystemUI;

public final class ExpenseSystemEventBus {

    public static void post(final Object event) {
        ExpenseSystemUI.postEvent(event);
    }

    public static void register(final Object object) {
      ExpenseSystemUI.registerEventListener(object);
    }

    public static void unregister(final Object object) {
      ExpenseSystemUI.unregisterEventListener(object);
    }
}
