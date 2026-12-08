package service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import model.TicketSnapshot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TicketStorageService {
    private final ObjectMapper mapper;
    private final Path storagePath;

    public TicketStorageService(Path storagePath) {
        this.storagePath = storagePath;
        this.mapper = new ObjectMapper();
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public List<TicketSnapshot> loadSnapshots() throws IOException {
        if (Files.notExists(storagePath)) {
            return new ArrayList<>();
        }
        String content = Files.readString(storagePath);
        if (content.isBlank()) {
            return new ArrayList<>();
        }
        return mapper.readValue(content, new TypeReference<List<TicketSnapshot>>() {});
    }

    public void saveSnapshots(List<TicketSnapshot> snapshots) throws IOException {
        Path parent = storagePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        mapper.writeValue(storagePath.toFile(), snapshots);
    }
}
