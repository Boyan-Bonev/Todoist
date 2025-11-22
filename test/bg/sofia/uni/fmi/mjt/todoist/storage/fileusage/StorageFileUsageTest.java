package bg.sofia.uni.fmi.mjt.todoist.storage.fileusage;

import bg.sofia.uni.fmi.mjt.todoist.exceptions.DataFormatException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static bg.sofia.uni.fmi.mjt.todoist.task.Task.FORMATTER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class StorageFileUsageTest {

    private static Type type;
    private static Gson gson;

    @TempDir
    private Path tempFile;

    @BeforeAll
    public static void setUp() {
        type = new TypeToken<Map<Integer, String>>() {}.getType();
        gson = new GsonBuilder().setPrettyPrinting()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter(FORMATTER))
                .create();
    }

    @BeforeEach
    public void setUpTestCase() throws IOException {
        tempFile = Files.createTempFile("empty", ".json");
    }

    @Test
    void testValidateFilePathNullPath() {
        assertThrows(IllegalArgumentException.class, () -> StorageFileUsage.importMapFromFile(null, type),
                "Null file path should lead to throwing IllegalArgumentException!");
    }

    @Test
    void testValidateFilePathEmptyPath() {
        assertThrows(IllegalArgumentException.class, () -> StorageFileUsage.importMapFromFile("", type),
                "Empty file path should lead to throwing IllegalArgumentException!");
    }

    @Test
    void testValidateFilePathDoesntEndWithJSON() {
        assertThrows(IllegalArgumentException.class, () -> StorageFileUsage.importMapFromFile("file.txt", type),
                "file path ending not with json should lead to throwing IllegalArgumentException!");
    }

    @Test
    void testImportMapFromFileInvalidJson() throws IOException {
        String invalidJson = "{\"key : 1;";
        try (FileWriter writer = new FileWriter(tempFile.toFile())) {
            writer.write(invalidJson);
        }

        assertThrows(DataFormatException.class, () -> StorageFileUsage.importMapFromFile(tempFile.toString(), type),
                "Invalid json file should cause a thrown DataFormatException!");
    }

    @Test
    void testImportMapFromFileInvalidJSONFormat() throws IOException {
        Map<String, Integer> tempMap = Map.of("one", 1);
        try (FileWriter writer = new FileWriter(tempFile.toFile())) {
            gson.toJson(tempMap, writer);
        }

        assertThrows(DataFormatException.class, () -> StorageFileUsage.importMapFromFile(tempFile.toString(), type),
                "Invalid format in json file should cause a thrown DataFormatException!");
    }

    @Test
    void testImportMapFromFileThrowIOException() {
        assertThrows(IOException.class, () -> StorageFileUsage.importMapFromFile("file.json", type),
                "Wrong file should throw IOException!");
    }

    @Test
    void testImportMapFromFileValidMap() throws DataFormatException, IOException {
        Map<Integer, String> tempMap = new HashMap<>();
        tempMap.put(1, "one");
        tempMap.put(2, "two");

        try (FileWriter writer = new FileWriter(tempFile.toFile())) {
            gson.toJson(tempMap, writer);
        }

        Map<Integer, String> importedMap = StorageFileUsage.importMapFromFile(tempFile.toString(), type);

        assertEquals(tempMap, importedMap, "the two maps should be the same!");
    }



    @Test
    void testImportMapFromFileComplexMap() throws IOException {
        Type mapType = new TypeToken<Map<String, Map<String, Integer>>>() {}.getType();
        Map<String, Map<String, Integer>> tempMap = new HashMap<>();
        tempMap.put("one", new HashMap<>());
        tempMap.get("one").put("two", 3);
        tempMap.put("two", new HashMap<>());
        tempMap.get("two").put("three", 4);

        try (FileWriter writer = new FileWriter(tempFile.toFile())) {
            gson.toJson(tempMap, writer);
        }

        Map<String, Map<String, Integer>> importedMap = StorageFileUsage.importMapFromFile(tempFile.toString(), mapType);

        assertEquals(tempMap, importedMap, "the two maps should be the same!");
    }

    @Test
    void testExportToFileIOException() {
        assertThrows(IOException.class, () -> StorageFileUsage.exportToFile("wrong" + File.separator + "file.json", null),
                "Invalid file should lead to thrown IOException!");
    }

    @Test
    void testExportToFileValidFile() throws IOException {
        String name = "name";
        StorageFileUsage.exportToFile(tempFile.toString(), name);
        String nameFromJson;
        try (FileReader reader = new FileReader(tempFile.toFile())) {
            Gson gson = new Gson();
            nameFromJson = gson.fromJson(reader, String.class);
        }
        assertEquals(name, nameFromJson, "the name should be the same!");
    }
}
