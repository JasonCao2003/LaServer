package com.laserver.api.admin;

import jakarta.servlet.ServletException;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.List;
import org.apache.catalina.AccessLog;
import org.apache.catalina.connector.Request;
import org.apache.catalina.connector.Response;
import org.apache.catalina.valves.ValveBase;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.stereotype.Component;

@Component
class RecentRequests extends ValveBase implements AccessLog, WebServerFactoryCustomizer<TomcatServletWebServerFactory> {
    record Entry(LocalDateTime time, String ip, String method, String path, int status, long bytes) {}
    private final ArrayDeque<Entry> entries = new ArrayDeque<>(10);

    RecentRequests() { super(true); }

    public void customize(TomcatServletWebServerFactory factory) { factory.addEngineValves(this); }

    public void invoke(Request request, Response response) throws IOException, ServletException {
        getNext().invoke(request, response);
    }

    public synchronized void log(Request request, Response response, long elapsed) {
        String path = request.getRequestURI();
        if (request.getAttribute("laserver.panel") != null || path == null || path.isBlank()
                || request.getMethod() == null || "/favicon.ico".equals(path)) return;
        if (entries.size() == 10) entries.removeLast();
        entries.addFirst(new Entry(LocalDateTime.now().withNano(0), request.getRemoteAddr(), request.getMethod(),
                request.getRequestURI(), response.getStatus(), response.getBytesWritten(false)));
    }

    synchronized List<Entry> latest() { return List.copyOf(entries); }
    public void setRequestAttributesEnabled(boolean enabled) {}
    public boolean getRequestAttributesEnabled() { return false; }
}
