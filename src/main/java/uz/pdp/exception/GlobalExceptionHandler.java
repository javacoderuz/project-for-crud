package uz.pdp.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;

import java.util.Locale;

@ControllerAdvice
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @ExceptionHandler(NotFoundException.class)
    public ModelAndView notFound(NotFoundException e, HttpServletRequest request, Locale locale) {
        return errorPage(HttpStatus.NOT_FOUND, request, locale, e.getCode(), e.getArgs());
    }

    @ExceptionHandler(InvalidFileException.class)
    public ModelAndView invalidFile(InvalidFileException e, HttpServletRequest request, Locale locale) {
        return errorPage(HttpStatus.BAD_REQUEST, request, locale, e.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ModelAndView tooLarge(HttpServletRequest request, Locale locale) {
        return errorPage(HttpStatus.CONTENT_TOO_LARGE, request, locale, "error.file.size");
    }

    /** Masalan: /links/abc */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ModelAndView badParameter(HttpServletRequest request, Locale locale) {
        return errorPage(HttpStatus.BAD_REQUEST, request, locale, "error.badRequest");
    }

    /** Qolgan hamma xatolar. Spring'ning o'z xatolari (404, 405...) statusini saqlab qoladi. */
    @ExceptionHandler(Exception.class)
    public ModelAndView other(Exception e, HttpServletRequest request, Locale locale) {
        if (e instanceof ErrorResponse response && response.getStatusCode().is4xxClientError()) {
            boolean notFound = response.getStatusCode().value() == 404;
            return errorPage(response.getStatusCode(), request, locale,
                    notFound ? "error.page.notFound" : "error.badRequest");
        }
        e.printStackTrace();
        return errorPage(HttpStatus.INTERNAL_SERVER_ERROR, request, locale, "error.server");
    }

    private ModelAndView errorPage(HttpStatusCode status, HttpServletRequest request,
                                   Locale locale, String code, Object... args) {
        ModelAndView mav = new ModelAndView("error");
        mav.setStatus(status);
        mav.addObject("status", status.value());
        mav.addObject("message", messageSource.getMessage(code, args, locale));
        mav.addObject("path", request.getRequestURI());
        return mav;
    }
}
