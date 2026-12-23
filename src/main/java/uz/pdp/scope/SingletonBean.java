package uz.pdp.scope;

import org.springframework.stereotype.Component;

import java.util.UUID;

/** singleton (default): butun dastur uchun bitta. */
@Component
public class SingletonBean {
    private final String id = UUID.randomUUID().toString();

    public String getId() {
        return id;
    }
}
