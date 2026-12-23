package uz.pdp.exception;

import lombok.Getter;

/** code - messages.properties dagi kalit, args - {0}, {1} o'rniga qo'yiladi. */
@Getter
public class NotFoundException extends RuntimeException {
    private final String code;
    private final Object[] args;

    public NotFoundException(String code, Object... args) {
        super(code);
        this.code = code;
        this.args = args;
    }
}
