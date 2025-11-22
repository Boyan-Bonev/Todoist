package bg.sofia.uni.fmi.mjt.todoist.storage.fileusage;

import bg.sofia.uni.fmi.mjt.todoist.exceptions.DataFormatException;
import bg.sofia.uni.fmi.mjt.todoist.task.Task;
import bg.sofia.uni.fmi.mjt.todoist.user.User;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonIOException;
import com.google.gson.JsonSyntaxException;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.Map;

import static java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME;

public class StorageFileUsage {

    private static final String JSON_EXTENSION = ".json";

    /**
     * Imports data from a file into the storage.
     *
     * @param <K> - the key for the map
     * @param <V> - the value for the map
     * @param filePath - the path to the file from which to import data.
     * @param type - the type of the data that's to be imported
     * @throws IOException              If an I/O error occurs during file reading.
     * @throws IllegalArgumentException If the filePath is null, empty or not a json file.
     * @throws DataFormatException      If the data in the file is in an unexpected format.
     * @return A map of the given type read from the filePath if read correctly, null otherwise
     */
    public static <K, V> Map<K, V> importMapFromFile(String filePath, Type type)
            throws IOException, IllegalArgumentException, DataFormatException {
        validateFilePath(filePath);

        try (FileReader reader = new FileReader(filePath)) {
            Gson gson = new GsonBuilder().setPrettyPrinting()
                    .registerTypeAdapter(LocalDateTime.class,
                            new LocalDateTimeAdapter(ISO_LOCAL_DATE_TIME))
                    .create();

            return gson.fromJson(reader, type);

        } catch (JsonSyntaxException e) {
            throw new DataFormatException(
                    "Problem with the JSON syntax: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new IOException(
                    "Error reading from file: " + e.getMessage(), e);
        }
    }


    /**
     * Exports the data from the storage to a file.
     *
     * @param <T> - the type of the data that's to be exported
     * @param filePath - the path to the file to which to export data.
     * @param data - the data to be exported
     * @throws IOException              if an I/O error occurs during file writing.
     * @throws IllegalArgumentException if the filePath is null, empty or not a json file.
     */
    public static <T> void exportToFile(String filePath, T data)
            throws IOException, IllegalArgumentException {
        validateFilePath(filePath);

        try (FileWriter writer = new FileWriter(filePath)) {
            Gson gson = new GsonBuilder().setPrettyPrinting()
                    .registerTypeAdapter(LocalDateTime.class,
                            new LocalDateTimeAdapter(ISO_LOCAL_DATE_TIME))
                    .create();
            gson.toJson(data, writer);

        } catch (IOException | JsonIOException e) {
            throw new IOException(
                    "Error writing to file: " + e.getMessage(), e);
        }
    }

    private static void validateFilePath(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException(
                    "The file path cannot be null or empty!");
        }
        if (!filePath.toLowerCase().endsWith(JSON_EXTENSION)) {
            throw new IllegalArgumentException(
                    "File path must end with " + JSON_EXTENSION);
        }
    }
}
