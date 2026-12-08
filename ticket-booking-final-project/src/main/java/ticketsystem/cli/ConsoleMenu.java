package ticketsystem.cli;

import ticketsystem.exception.TicketBookingException;
import ticketsystem.model.EventTicket;
import ticketsystem.model.TicketCategory;
import ticketsystem.model.TicketOrder;
import ticketsystem.model.TicketSnapshot;
import ticketsystem.service.TicketBookingService;
import ticketsystem.storage.JsonTicketStorage;

import java.util.List;

public class ConsoleMenu {
    private static final int EXIT_OPTION = 0;

    private final TicketBookingService bookingService;
    private final JsonTicketStorage storage;
    private final InputReader input;
    private final TicketOrder currentOrder;

    public ConsoleMenu(
            TicketBookingService bookingService,
            JsonTicketStorage storage,
            InputReader input,
            int orderCapacity
    ) {
        this.bookingService = bookingService;
        this.storage = storage;
        this.input = input;
        this.currentOrder = new TicketOrder(orderCapacity);
    }

    public void run() {
        System.out.println("=== Система бронирования билетов ===");
        showSavedHistoryOnStart();

        boolean running = true;
        while (running) {
            printMenu();
            int choice = input.readIntInRange("Выберите пункт меню: ", EXIT_OPTION, 7);
            try {
                switch (choice) {
                    case 1 -> handleAddStandardTicket();
                    case 2 -> handleAddVipTicket();
                    case 3 -> handleAddGroupTicket();
                    case 4 -> handleShowCurrentOrder();
                    case 5 -> handleFilterByCategory();
                    case 6 -> handleCancelTicket();
                    case 7 -> handleSaveAndShowSnapshots();
                    case EXIT_OPTION -> {
                        saveCurrentOrderIfNotEmpty();
                        running = false;
                        System.out.println("Работа программы завершена.");
                    }
                    default -> System.out.println("Неизвестная команда.");
                }
            } catch (TicketBookingException | IllegalArgumentException e) {
                System.out.println("Ошибка операции: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("
--- Меню ---");
        System.out.println("1. Оформить обычный / студенческий билет");
        System.out.println("2. Оформить VIP-билет");
        System.out.println("3. Оформить групповой билет");
        System.out.println("4. Показать текущий заказ (сортировка по цене)");
        System.out.println("5. Фильтровать билеты по категории");
        System.out.println("6. Отменить билет по коду");
        System.out.println("7. Сохранить текущий заказ в JSON и показать архив");
        System.out.println("0. Выход");
    }

    private void showSavedHistoryOnStart() {
        try {
            List<TicketSnapshot> saved = storage.loadAll();
            System.out.println("Загружено сохранённых записей из JSON: " + saved.size());
        } catch (TicketBookingException e) {
            System.out.println("Предупреждение: не удалось прочитать архив (" + e.getMessage() + ")");
        }
    }

    private void handleAddStandardTicket() throws TicketBookingException {
        String code = input.readNonBlankString("Код билета (например, T-101): ");
        String eventName = input.readNonBlankString("Название мероприятия: ");
        double basePrice = input.readPositiveDouble("Базовая цена: ");
        int typeChoice = input.readIntInRange("Категория (1 - Обычный, 2 - Студенческий): ", 1, 2);
        TicketCategory category = (typeChoice == 1) ? TicketCategory.REGULAR : TicketCategory.STUDENT;
        String section = input.readNonBlankString("Сектор / ряд: ");
        double extraDiscount = input.readDoubleInRange("Дополнительная скидка (0 - 90%): ", 0.0, 90.0);

        EventTicket ticket = bookingService.createStandardTicket(
                code, eventName, basePrice, category, section, extraDiscount
        );
        bookingService.bookTicket(currentOrder, ticket);
        System.out.println("Добавлен билет: " + ticket);
    }

    private void handleAddVipTicket() throws TicketBookingException {
        String code = input.readNonBlankString("Код билета (например, V-201): ");
        String eventName = input.readNonBlankString("Название мероприятия: ");
        double basePrice = input.readPositiveDouble("Базовая цена: ");
        String loungeName = input.readNonBlankString("Название VIP-ложи: ");
        double surcharge = input.readDoubleInRange("Наценка за ложу: ", 0.0, 1_000_000.0);

        EventTicket ticket = bookingService.createVipTicket(code, eventName, basePrice, loungeName, surcharge);
        bookingService.bookTicket(currentOrder, ticket);
        System.out.println("Добавлен VIP-билет: " + ticket);
    }

    private void handleAddGroupTicket() throws TicketBookingException {
        String code = input.readNonBlankString("Код билета (например, G-301): ");
        String eventName = input.readNonBlankString("Название мероприятия: ");
        double pricePerPerson = input.readPositiveDouble("Цена за одного человека: ");
        int groupSize = input.readIntInRange("Количество человек (2 - 50): ", 2, 50);

        EventTicket ticket = bookingService.createGroupTicket(code, eventName, pricePerPerson, groupSize);
        bookingService.bookTicket(currentOrder, ticket);
        System.out.println("Добавлен групповой билет: " + ticket);
    }

    private void handleShowCurrentOrder() {
        if (currentOrder.isEmpty()) {
            System.out.println("Текущий заказ пуст.");
            return;
        }
        System.out.println("Билеты в текущем заказе:");
        for (EventTicket ticket : currentOrder.getSortedTickets()) {
            System.out.println("  " + ticket);
        }
        System.out.printf("Итоговая сумма заказа: %.2f руб.%n", bookingService.calculateTotalRevenue(currentOrder));
    }

    private void handleFilterByCategory() {
        if (currentOrder.isEmpty()) {
            System.out.println("Текущий заказ пуст.");
            return;
        }
        System.out.println("1 - REGULAR, 2 - STUDENT, 3 - VIP, 4 - GROUP");
        int catChoice = input.readIntInRange("Выберите категорию: ", 1, 4);
        TicketCategory selected = TicketCategory.values()[catChoice - 1];

        List<EventTicket> filtered = bookingService.filterTickets(
                currentOrder,
                ticket -> ticket.getCategory() == selected
        );
        if (filtered.isEmpty()) {
            System.out.println("Билетов категории " + selected + " в заказе нет.");
            return;
        }
        for (EventTicket ticket : filtered) {
            System.out.println("  " + ticket);
        }
    }

    private void handleCancelTicket() throws TicketBookingException {
        if (currentOrder.isEmpty()) {
            System.out.println("Текущий заказ пуст — отменять нечего.");
            return;
        }
        String code = input.readNonBlankString("Введите код билета для отмены: ");
        bookingService.cancelTicket(currentOrder, code);
        System.out.println("Билет " + code + " удалён из заказа.");
    }

    private void handleSaveAndShowSnapshots() throws TicketBookingException {
        List<TicketSnapshot> allSnapshots = storage.loadAll();
        List<TicketSnapshot> currentSnapshots = bookingService.createSortedSnapshots(currentOrder);
        allSnapshots.addAll(currentSnapshots);
        storage.saveAll(allSnapshots);

        System.out.println("Сохранено в файл: " + storage.getStoragePath().toAbsolutePath());
        System.out.println("Всего записей в JSON-архиве: " + allSnapshots.size());
        for (TicketSnapshot snapshot : allSnapshots) {
            System.out.printf(
                    "  [%s] %s | %s | %s | %.2f руб.%n",
                    snapshot.ticketCode(),
                    snapshot.eventName(),
                    snapshot.category().getDisplayName(),
                    snapshot.details(),
                    snapshot.finalPrice()
            );
        }
    }

    private void saveCurrentOrderIfNotEmpty() {
        if (currentOrder.isEmpty()) {
            return;
        }
        try {
            List<TicketSnapshot> allSnapshots = storage.loadAll();
            allSnapshots.addAll(bookingService.createSortedSnapshots(currentOrder));
            storage.saveAll(allSnapshots);
            System.out.println("Текущий заказ автоматически сохранён в " + storage.getStoragePath());
        } catch (TicketBookingException e) {
            System.out.println("Не удалось автосохранить заказ: " + e.getMessage());
        }
    }
}
