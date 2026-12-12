# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project status

ExpenseSystem is a Spring Boot 4 + Vaadin Flow 25 app (Java 21, PostgreSQL), being **migrated from Vaadin 8**. `AGENTS.md` holds the migration rules and must be followed. In short:

- Change only `pl.kostro.expensesystem.ui`; leave `model`, `utils` and the rest alone.
- Keep the existing UI, layout and colors. Update imports and APIs. If an element can't be migrated, comment it out instead of redesigning it.
- Keep the `*Design` (UI structure) / `*View` (logic) split. Never merge the two.
- Get Spring beans with `AppCtxProvider.getBean(X.class)`, not `@Autowired`.
- Add-on replacements: calendar uses `org.vaadin.stefan.fullcalendar2`; grid layout uses `vcf-gridlayout`; month-resolution DateField uses `vcf-month-picker-flow`.
- SCSS was migrated to CSS under `src/main/resources/META-INF/resources/themes/expensesystem/`, keeping the SCSS file names. It must stay a static resource: `@StyleSheet` paths are served from `META-INF/resources`, not from `src/main/frontend`.
- Reference for migration patterns: https://github.com/vaadin/bookstore-example

## Commands

```bash
mvn spring-boot:run          # run in dev mode (Vite dev server) at http://localhost:8080
mvn clean package            # build target/expensesystem.war (runs vaadin build-frontend)
mvn compile                  # quick compile check
```

The app needs PostgreSQL: `JDBC_DATABASE_URL` (default `jdbc:postgresql://localhost:5432/expensesystem`); `PORT` defaults to 8080. Hibernate `ddl-auto=none`, so the schema must already exist. There are no tests (`src/test` does not exist).

## Architecture

- `SpringMain`: Spring Boot entry point with `@EnableScheduling` (see `utils/scheduler`).
- `AppCtxProvider`: static access to the Spring context, used by the UI.
- `model/`: JPA entities, repositories, and `*Service` interfaces with `*ServiceImpl` classes. Sheet data can be encrypted per expense sheet (`utils/encryption`, `ExpenseSheetService.encrypt/decrypt`).
- `ui/ExpenseSystemAppShell`: loads the Aura stylesheet and `themes/expensesystem/styles.css`. Brand colors are set as `--aura-*` variables (Aura ignores the `--lumo-*` ones).
- `ui/ExpenseSystemUI`: a `VaadinServiceInitListener`, not a Vaadin 8 UI. Per UI it does three things:
  - attaches a Guava `EventBus` (used through `ui/event/ExpenseSystemEventBus` and `ExpenseSystemEvent`);
  - sets locale and timezone (Europe/Warsaw);
  - acts as the auth guard: it reroutes to `LoginView` unless a `RealUserEntity` is in the `VaadinSession`, and `navigateAfterLogin()` restores the original target.
- Routes: `""` (`HomeView`, redirect only), `login`, `expenseSheet[/:id]` and `account`. The last two use `MainView` (an `AppLayout` with a drawer menu) as their layout.
- `ExpenseView` is the main screen. It doesn't route to the month, table, chart and user-summary sub-views; it swaps them in place (`mainView.add(new MonthView())`, etc.). The current sheet is kept in the session as `VaadinSession.getAttribute(ExpenseSheetEntity.class)`.
- `ui/views/settingsPage`: dialogs for sheets, categories, users and passwords.
- `ui/components`: grids, forms and the calendar wrapper (`ExpenseCalendar`, `CalendarConverter`).
- i18n: `Msg.get(key)` reads `src/main/resources/messages*.properties` (English and Polish).
