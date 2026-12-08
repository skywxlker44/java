package ticketsystem.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ticketsystem.exception.TicketBookingException;
import ticketsystem.model.TicketSnapshot;
import ticketsystem.util.ValidationUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class JsonTicketStorage {
    private final Path storagePath;
    private final ObjectMapper objectMapper;

    public JsonTicketStorage(Path storagePath) {
        this.storagePath = ValidationUtils.requireNonNull(storagePath, "storagePath");
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public List<TicketSnapshot> loadAll() throws TicketBookingException {
        if (Files.notExists(storagePath)) {
            return new ArrayList<>();
        }
        try {
            String rawJson = Files.readString(storagePath);
            if (rawJson.isBlank()) {
                return new ArrayList<>();
            }
            return objectMapper.readValue(rawJson, new TypeReference<List<TicketSnapshot>>() {});
        } catch (IOException e) {
            throw new TicketBookingException("Ошибка чтения JSON-файла: " + e.getMessage(), e);
        }
    }

    public void saveAll(List<TicketSnapshot> snapshots) throws TicketBookingException {
        ValidationUtils.requireNonNull(snapshots, "snapshots");
        try {
            Path parentDir = storagePath.getParent();
            if (parentDir != null) {
                Files.createDirectories(parentDir);
            }
            objectMapper.writeValue(storagePath.toFile(), snapshots);
        } catch (IOException e) {
            throw new TicketBookingException("Ошибка записи JSON-файла: " + e.getMessage(), e);
        }
    }

    public Path getStoragePath() {
        return storagePath;
    }
}
