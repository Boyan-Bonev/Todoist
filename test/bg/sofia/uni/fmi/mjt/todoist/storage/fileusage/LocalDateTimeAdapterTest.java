package bg.sofia.uni.fmi.mjt.todoist.storage.fileusage;

import bg.sofia.uni.fmi.mjt.todoist.task.Task;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static bg.sofia.uni.fmi.mjt.todoist.task.Task.FORMATTER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;

public class LocalDateTimeAdapterTest {

    private static StringWriter stringWriter;
    private static JsonWriter jsonWriter;

    private static LocalDateTimeAdapter adapter;

    @BeforeAll
    public static void setUp() {
        adapter = new LocalDateTimeAdapter(FORMATTER);
    }

    @BeforeEach
    public void setUpTestCase() {
        stringWriter = new StringWriter();
        jsonWriter = new JsonWriter(stringWriter);
        adapter = new LocalDateTimeAdapter(FORMATTER);
    }

    @Test
    public void testWriteNullDateTime() throws IOException {
        adapter.write(jsonWriter, null);
        jsonWriter.flush();

        assertEquals("null", stringWriter.toString(),
                "write should write null through the JsonWriter!");
    }

    @Test
    public void testWriteNonNullDateTime() throws IOException {
        adapter.write(jsonWriter, LocalDateTime.now());
        jsonWriter.flush();

        assertEquals("\"" + FORMATTER.format(LocalDateTime.now()) + "\"", stringWriter.toString(),
                "write should write the current date through the JsonWriter!");
    }

    @Test
    void testWriteThrowIOException() throws IOException {
        JsonWriter jsonWriter = Mockito.mock(JsonWriter.class);
        LocalDateTime dateTime = LocalDateTime.now();

        Mockito.doThrow(IOException.class).when(jsonWriter).value(Mockito.anyString());

        assertThrows(IOException.class, () -> adapter.write(jsonWriter, dateTime),
            "write should throw an IOException!");

        verify(jsonWriter).value(Mockito.anyString());
    }

    @Test
    void testReadThrowIOException() throws IOException {
        JsonReader jsonReader = Mockito.mock(JsonReader.class);

        Mockito.doThrow(IOException.class).when(jsonReader).peek();

        assertThrows(IOException.class, () -> adapter.read(jsonReader),
                "read should throw an IOException!");

        verify(jsonReader).peek();
    }

    @Test
    void testReadNullDateTime() throws IOException {
        JsonReader jsonReader = new JsonReader(new StringReader("null"));

        assertNull(adapter.read(jsonReader),
                "read should return null through the JsonReader with null content!");
    }

    @Test
    void testReadNonNullDateTime() throws IOException {
        String now = LocalDateTime.now().format(FORMATTER);
        JsonReader jsonReader = new JsonReader(
                new StringReader("\"" + now + "\""));

        assertEquals(now, adapter.read(jsonReader).format(FORMATTER),
                "read should return the same LocalDateTime formatted object!");
    }
}
