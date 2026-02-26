package com.example.finapp.service;

import com.example.finapp.model.AppState;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.nio.file.Path;

public final class Storage {
    private static final String FILE_NAME = "data.json";
    private final ObjectMapper mapper;
    private final Path path;

    public Storage(Path directory) {
        this.path = directory.resolve(FILE_NAME);
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public AppState loadOrCreate() {
        File f = path.toFile();
        if (!f.exists()) return new AppState();
        try {
            AppState st = mapper.readValue(f, AppState.class);
            if (st.values == null || st.timestamps == null) return new AppState();
            return st;
        } catch (Exception e) {
            return new AppState();
        }
    }
    public void saveArchive(AppState state) {
        try {
            String fileName = "report_" +
                    java.time.LocalDateTime.now()
                            .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
                    + ".json";

            // Берем папку где лежит data.json
            Path baseDir = path.getParent();
            Path reportsDir = baseDir.resolve("reports");

            if (!java.nio.file.Files.exists(reportsDir)) {
                java.nio.file.Files.createDirectories(reportsDir);
            }

            Path archiveFile = reportsDir.resolve(fileName);

            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(archiveFile.toFile(), state);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void save(AppState st) {
        try {
            mapper.writeValue(path.toFile(), st);
        } catch (Exception ignored) {}
    }

    public Path getPath() {
        return path;
    }
}
