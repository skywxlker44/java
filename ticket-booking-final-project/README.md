# Ticket Booking System — Итоговый проект

Консольное Java-приложение для управления бронированием билетов на мероприятия с сохранением данных в JSON.

## Архитектура проекта (14 типов в 7 пакетах)

- `ticketsystem.app` — точка входа (`Main`).
- `ticketsystem.cli` — консольный интерфейс и чтение команд (`ConsoleMenu`, `InputReader`).
- `ticketsystem.model` — предметная модель: перечисление `TicketCategory`, запись `TicketSnapshot`, абстрактный класс `EventTicket` и наследники `StandardTicket`, `VipTicket`, `GroupTicket`, а также коллекция `TicketOrder`.
- `ticketsystem.service` — бизнес-логика выпуска, поиска, фильтрации и расчёта стоимости (`TicketBookingService`).
- `ticketsystem.storage` — сохранение и загрузка снимков билетов в JSON через Jackson (`JsonTicketStorage`).
- `ticketsystem.exception` — иерархия пользовательских исключений (`TicketBookingException`, `DuplicateTicketException`, `TicketNotFoundException`).
- `ticketsystem.util` — параметризованные вспомогательные методы валидации (`ValidationUtils`).

## Запуск

1. Откройте папку проекта в IntelliJ IDEA (как Maven-проект) и дождитесь загрузки зависимостей (`jackson-databind`).
2. Запустите `ticketsystem.app.Main`.
3. Все изменения автоматически сохраняются в файл `data/tickets.json`.
