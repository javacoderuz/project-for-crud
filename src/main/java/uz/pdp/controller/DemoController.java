package uz.pdp.controller;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import uz.pdp.entity.Link;
import uz.pdp.scope.PrototypeBean;
import uz.pdp.scope.RequestBean;
import uz.pdp.scope.SingletonBean;
import uz.pdp.scope.VisitCounter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Bean scope'lar va SpEL misollari. */
@Controller
public class DemoController {

    // ${...} - properties dan, #{...} - SpEL ifoda
    @Value("${app.name}")
    private String appName;
    @Value("#{'${app.name}'.toUpperCase()}")
    private String upperName;
    @Value("#{systemProperties['java.version']}")
    private String javaVersion;
    @Value("#{T(java.lang.Math).max(10, 25)}")
    private int max;
    @Value("#{singletonBean.id}")
    private String otherBeanField;
    @Value("#{'${app.owner:}'.isEmpty() ? 'noma''lum' : '${app.owner:}'}")
    private String owner;

    private final SingletonBean singletonBean;
    private final RequestBean requestBean;
    private final VisitCounter visitCounter;
    private final ObjectProvider<PrototypeBean> prototypeProvider;

    public DemoController(SingletonBean singletonBean, RequestBean requestBean,
                          VisitCounter visitCounter, ObjectProvider<PrototypeBean> prototypeProvider) {
        this.singletonBean = singletonBean;
        this.requestBean = requestBean;
        this.visitCounter = visitCounter;
        this.prototypeProvider = prototypeProvider;
    }

    @GetMapping("/scopes")
    public String scopes(Model model) {
        Map<String, Object> rows = new LinkedHashMap<>();
        rows.put("singleton", singletonBean.getId());
        rows.put("request (1)", requestBean.getId());
        rows.put("request (2)", requestBean.getId());
        rows.put("prototype (1)", prototypeProvider.getObject().getId());
        rows.put("prototype (2)", prototypeProvider.getObject().getId());
        rows.put("session (count)", visitCounter.getCount());
        model.addAttribute("title", "Bean scopes");
        model.addAttribute("rows", rows);
        return "demo";
    }

    @GetMapping("/spel")
    public String spel(Model model) {
        Map<String, Object> rows = new LinkedHashMap<>();
        rows.put("${app.name}", appName);
        rows.put("#{'${app.name}'.toUpperCase()}", upperName);
        rows.put("#{systemProperties['java.version']}", javaVersion);
        rows.put("#{T(java.lang.Math).max(10, 25)}", max);
        rows.put("#{singletonBean.id}", otherBeanField);
        rows.put("ternary", owner);

        // SpEL ni kod ichida ishlatish. Foydalanuvchi kiritgan matnni bu yerga BERMANG!
        ExpressionParser parser = new SpelExpressionParser();
        StandardEvaluationContext context = new StandardEvaluationContext();
        context.setVariable("links", List.of(
                Link.builder().id(1).title("Spring").build(),
                Link.builder().id(2).title("Thymeleaf").build()));
        for (String expression : List.of(
                "2 + 3 * 4",
                "#links.size()",
                "#links.![title]",
                "#links.?[id > 1].![title]",
                "#links[0].title matches 'S.*'")) {
            rows.put(expression, parser.parseExpression(expression).getValue(context));
        }
        model.addAttribute("title", "SpEL");
        model.addAttribute("rows", rows);
        return "demo";
    }
}
