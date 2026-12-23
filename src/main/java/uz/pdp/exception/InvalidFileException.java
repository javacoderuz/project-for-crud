package uz.pdp.exception;

/** message - messages.properties dagi kalit. */
public class InvalidFileException extends RuntimeException {
    public InvalidFileException(String code) {
        super(code);
    }
}
