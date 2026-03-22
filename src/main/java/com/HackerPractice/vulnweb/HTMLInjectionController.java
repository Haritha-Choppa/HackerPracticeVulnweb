package com.HackerPractice.vulnweb;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HTMLInjectionController {

    /* HTML Injection Menu Page */
    @GetMapping("/html-injection")
    public String menu() {
        return "html-injection";
    }

    /* SEARCH INJECTION (same URL handles both page + result) */
    @GetMapping("/html-search")
    public String search(@RequestParam(required = false) String q, Model model) {

        model.addAttribute("query", q);

        return "html-search";
    }

    /* LOGIN PAGE */
    @GetMapping("/html-login")
    public String loginPage() {
        return "html-login";
    }

    /* LOGIN INJECTION */
    @PostMapping("/html-login")
    public String login(@RequestParam String username, Model model) {

        model.addAttribute("username", username);

        return "html-login";
    }
    /* IFRAME INJECTION PAGE */

@GetMapping("/iframe-injection")
public String iframe(@RequestParam(required = false) String q, Model model){

    model.addAttribute("query", q);

    // Extract iframe src
    if(q != null && q.contains("src=\"")){

        try{
            String url = q.split("src=\"")[1].split("\"")[0];
            model.addAttribute("iframeUrl", url);
        }catch(Exception e){
            model.addAttribute("iframeUrl", null);
        }

    }

    return "iframe-injection";
}
}