package com.coldchain.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.support.RequestContextUtils;

/**
 * GUI integration layer. When a client sends "Accept: application/json", the EXISTING controllers still run unchanged
 * (same URL security rules, SQL scoping, transactions and validation); this interceptor only serialises the model they
 * produced (or the redirect target plus flash message) as JSON instead of rendering the Thymeleaf view.
 */
@Component
public class JsonModelInterceptor implements HandlerInterceptor {
    private final ObjectMapper mapper;

    public JsonModelInterceptor(ObjectMapper mapper) { this.mapper = mapper; }

    @Override
    public void postHandle(HttpServletRequest req, HttpServletResponse res, Object handler, ModelAndView mv) throws Exception {
        String accept = req.getHeader("Accept");
        if (mv == null || accept == null || !accept.contains("application/json")) return;
        Map<String, Object> out = new LinkedHashMap<>();
        String view = mv.getViewName();
        if (view != null && view.startsWith("redirect:")) {
            out.put("redirect", view.substring("redirect:".length()));
            out.putAll(RequestContextUtils.getOutputFlashMap(req));
        } else {
            mv.getModel().forEach((k, v) -> { if (!k.startsWith("org.springframework")) out.put(k, v); });
        }
        out.put("_view", view);
        Object token = req.getAttribute(CsrfToken.class.getName());
        if (token == null) token = req.getAttribute("_csrf");
        if (token instanceof CsrfToken t) out.put("_csrf", t.getToken());
        res.setContentType("application/json;charset=UTF-8");
        mapper.writeValue(res.getOutputStream(), out);
        mv.clear();
    }
}
