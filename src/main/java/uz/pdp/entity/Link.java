package uz.pdp.entity;

import lombok.*;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Link {
    private Integer id;
    private String link;
    private String title;
    private String description;
    private String fileName;      // diskdagi nom (UUID.pdf)
    private String originalName;  // foydalanuvchi yuklagan nom
}
