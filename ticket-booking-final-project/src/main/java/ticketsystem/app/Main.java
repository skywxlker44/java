package ticketsystem.app;

import ticketsystem.cli.ConsoleMenu;
import ticketsystem.cli.InputReader;
import ticketsystem.service.TicketBookingService;
import ticketsystem.storage.JsonTicketStorage;

import java.nio.file.Path;
import java.util.Scanner;

public class Main {
    private static final Path DEFAULT_STORAGE_PATH = Path.of("data", "tickets.json");
    private static final int DEFAULT_ORDER_CAPACITY = 20;

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            InputReader inputReader = new InputReader(scanner);
            TicketBookingService bookingService = new TicketBookingService();
            JsonTicketStorage storage = new JsonTicketStorage(DEFAULT_STORAGE_PATH);

            ConsoleMenu menu = new ConsoleMenu(
                    bookingService,
                    storage,
                    inputReader,
                    DEFAULT_ORDER_CAPACITY
            );
            menu.run();
        }
    }
}
