package com.HackerPractice.vulnweb;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletResponse;

@Controller
public class ErrorController {

@GetMapping("/error")
public String error(
        @RequestParam(required = false) String error,
        HttpServletResponse response,
        Model model){

    if (error == null || error.isBlank()) {
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        model.addAttribute("errorMessage", "404 Not Found");
        return "error";
    }

    model.addAttribute("errorMessage", error);

    return "error";
}

@GetMapping("/text-injection")
public String textInjection(@RequestParam(required = false) String payload) {
    if (payload == null || payload.isBlank()) {
        return "text-injection";
    }

    String encoded = URLEncoder.encode(payload, StandardCharsets.UTF_8);
    return "redirect:/error?error=" + encoded;
}

@GetMapping("/text-injection/**")
public String textInjectionPathVariant(
        @RequestParam(required = false) String payload,
        @RequestParam(required = false) String error) {

    String resolved = payload;
    if (resolved == null || resolved.isBlank()) {
        resolved = error;
    }

    if (resolved == null || resolved.isBlank()) {
        return "redirect:/text-injection";
    }

    String encoded = URLEncoder.encode(resolved, StandardCharsets.UTF_8);
    return "redirect:/error?error=" + encoded;
}

}