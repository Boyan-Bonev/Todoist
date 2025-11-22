package bg.sofia.uni.fmi.mjt.todoist.exceptions;

public class DataFormatException extends RuntimeException {
    public DataFormatException(String message) {
      super(message);
    }

    public DataFormatException(String message, Throwable cause) {
      super(message, cause);
    }
}
