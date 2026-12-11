package com.laserver.api.admin;

import jakarta.servlet.http.*;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.UUID;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
class PanelAccess implements WebMvcConfigurer, HandlerInterceptor {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this);
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) {
        if (!(handler instanceof HandlerMethod method) || !PanelController.class.isAssignableFrom(method.getBeanType())) {
            return true;
        }
        req.setAttribute("laserver.panel", true);
        resp.setHeader("Cache-Control", "no-store");
        resp.setHeader("X-Frame-Options", "DENY");
        String host = req.getServerName();
        if (!localAddress(req.getRemoteAddr()) || !("localhost".equalsIgnoreCase(host) || localAddress(host))
                || req.getHeader("Forwarded") != null || req.getHeader("X-Forwarded-For") != null) {
            resp.setStatus(403);
            return false;
        }
        HttpSession session = req.getSession();
        synchronized (session) {
            if (session.getAttribute("panelToken") == null) {
                session.setAttribute("panelToken", UUID.randomUUID().toString());
            }
        }
        if ("POST".equals(req.getMethod()) && !session.getAttribute("panelToken").equals(req.getParameter("token"))) {
            resp.setStatus(403);
            return false;
        }
        return true;
    }

    private static boolean localAddress(String raw) {
        if (raw == null || (!raw.contains(":") && !raw.matches("[0-9.]+")) || !raw.matches("[0-9a-fA-F:.\\[\\]]+")) return false;
        try {
            InetAddress ip = InetAddress.getByName(raw);
            return ip.isLoopbackAddress() || ip.isLinkLocalAddress() || ip.isSiteLocalAddress()
                    || (ip.getAddress().length == 16 && (ip.getAddress()[0] & 0xfe) == 0xfc);
        } catch (UnknownHostException invalid) {
            return false;
        }
    }
}
