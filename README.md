# Spring MVC shablon

Java 25, Spring 7, Thymeleaf, Spring JDBC, PostgreSQL, Tomcat 11.

## Mavzu -> fayl

| Mavzu | Qayerda | Qo'shimcha kerak bo'ladi |
|---|---|---|
| Spring MVC sozlash | `config/DispatcherInitialization`, `config/WebMvcConfiguration` | `spring-webmvc` |
| Thymeleaf | `WebMvcConfiguration` (3 ta bean), `templates/` | `thymeleaf-spring6` |
| Spring JDBC | `config/JDBCConfig`, `dao/LinkDao`, `schema.sql` | `spring-jdbc`, `postgresql` |
| Validation | `dto/LinkDto`, `LinkController.create`, `templates/link/form.html` | `hibernate-validator`, `getValidator()` |
| i18n | `messageSource()`, `localeResolver()`, `LocaleChangeInterceptor`, `i18n/` | `?lang=uz`, `ru`, `en` |
| Interceptor | `interceptor/LoggingInterceptor` | `addInterceptors()` |
| Error handling | `exception/GlobalExceptionHandler`, `templates/error.html` | |
| Upload / download | `service/FileService`, `LinkController.download` | `multipartResolver()`, `setMultipartConfig()` |
| AOP | `aspect/LoggingAspect`, `aspect/Timed` | `aspectjweaver`, `@EnableAspectJAutoProxy` |
| Bean scopes | `scope/`, `/scopes` sahifasi | |
| SpEL | `controller/DemoController`, `/spel` sahifasi | |

## Yangi entity qo'shish (masalan Book)

1. `schema.sql` ga `create table if not exists books (...)`
2. `entity/Book`, `dto/BookDto` (validation shu yerda)
3. `dao/BookDao` -> `service/BookService` -> `controller/BookController`
4. `templates/book/` ga `list`, `form`, `view`
5. `i18n/` dagi 3 ta faylga `book.*` kalitlari

## Yangi loyihaga ko'chirganda

- `application.properties` da `db.url` ni o'zgartiring, bazani oldindan yarating: `create database nomi;`
- Paket `uz.pdp` bo'lmasa: `@ComponentScan("uz.pdp")` va `LoggingAspect` dagi pointcut'larni o'zgartiring.

## Ko'p uchraydigan xatolar

- `BindingResult` `@Valid` parametrdan darhol keyin turmasa, forma o'rniga 400 chiqadi.
- Formada `enctype="multipart/form-data"` bo'lmasa, fayl kelmaydi.
- Bean nomi aynan `multipartResolver`, `localeResolver`, `messageSource` bo'lishi kerak.
- `{0}` parametrli xabarda `'` o'rniga `''` yoziladi.
- AOP bir klass ichidagi `this.metod()` chaqiruvida ishlamaydi.
