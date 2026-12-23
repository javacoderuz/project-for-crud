package uz.pdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.validator.constraints.URL;

/** Formadan keladigan ma'lumot. {kalit} lar messages.properties dan olinadi. */
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class LinkDto {

    @NotBlank(message = "{link.link.notBlank}")
    @URL(regexp = "^(https?://.*)?$", message = "{link.link.url}")
    private String link;

    @NotBlank(message = "{link.title.notBlank}")
    @Size(max = 100, message = "{link.title.size}")
    private String title;

    @Size(max = 500, message = "{link.description.size}")
    private String description;
}
