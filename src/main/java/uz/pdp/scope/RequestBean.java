package uz.pdp.scope;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import java.util.UUID;

/** request: har bir HTTP so'rov uchun bitta. */
@Component
@RequestScope
public class RequestBean {
    private final String id = UUID.randomUUID().toString();

    public String getId() {
        return id;
    }
}
