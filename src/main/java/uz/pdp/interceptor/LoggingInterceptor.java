package uz.pdp.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import uz.pdp.scope.VisitCounter;

@Component
public class LoggingInterceptor implements HandlerInterceptor {

    private final VisitCounter visitCounter;

    public LoggingInterceptor(VisitCounter visitCounter) {
        this.visitCounter = visitCounter;
    }

    /** Controller'dan OLDIN. false qaytarilsa so'rov shu yerda to'xtaydi (masalan login tekshiruvi). */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute("startTime", System.currentTimeMillis());
        visitCounter.increment();
        return true;
    }

    /** Controller'dan KEYIN, HTML chizilishidan oldin. Modelga umumiy narsa qo'shish mumkin. */
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
                           Object handler, ModelAndView mav) {
        if (mav != null && mav.getViewName() != null && !mav.getViewName().startsWith("redirect:")) {
            mav.addObject("visits", visitCounter.getCount());
        }
    }

    /** Hammasi tugagandan keyin (xato bo'lsa ham). */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        long time = System.currentTimeMillis() - (long) request.getAttribute("startTime");
        System.out.println("[INTERCEPTOR] " + request.getMethod() + " " + request.getRequestURI()
                + " -> " + response.getStatus() + " (" + time + " ms)");
    }
}
