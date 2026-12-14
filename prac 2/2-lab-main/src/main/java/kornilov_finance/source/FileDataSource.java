package kornilov_finance.source;

import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

@RequiredArgsConstructor
public class FileDataSource implements DataSource {
    private final String filePath;

    @Override
    public List<String> readLines() throws IOException {
        return Files.readAllLines(Paths.get(filePath));
    }
}