package bg.sofia.uni.fmi.mjt.todoist.storage.fileusage;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

// Got this from the internet because
// we have not studied it but my project requires it
public class LocalDateTimeAdapter extends TypeAdapter<LocalDateTime> {

    private final DateTimeFormatter formatter;

    public LocalDateTimeAdapter(DateTimeFormatter formatter) {
        this.formatter = formatter;
    }

    @Override
    public void write(JsonWriter out, LocalDateTime dateTime)
            throws IOException {
        if (dateTime == null) {
            out.nullValue();
        } else {
            out.value(formatter.format(dateTime));
        }
    }

    @Override
    public LocalDateTime read(JsonReader in) throws IOException {
        if (Objects.requireNonNull(in.peek()) == JsonToken.NULL) {
            in.nextNull();
            return null;
        }
        String dateTimeString = in.nextString();
        if (dateTimeString == null || dateTimeString.equals("null")) {
            return null;
        }
        return LocalDateTime.parse(dateTimeString, formatter);
    }
}
