package fr.pd2s.backend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Controller to handle Single Page Application (SPA) routing.
 * Redirects all non-API and non-static routes to index.html so React Router can handle client-side routing.
 */
@Controller
public class SpaController {

    /**
     * Forwards all requests that are not API calls or static resources to index.html.
     * This ensures that refreshing the page on any React Router route works correctly.
     */
    @RequestMapping(value = "/**/{path:[^.]*}")
    public String forward(HttpServletRequest request) {
        String path = request.getRequestURI();
        
        if (path.startsWith("/api/") || 
            path.equals("/index.html") || 
            path.contains(".")) {
            return null;
        }
        
        return "forward:/index.html";
    }
}
