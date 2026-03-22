package com.HackerPractice.vulnweb;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

@GetMapping("/")
public String home(){
    return "vulnerabilities";
}

@GetMapping("/vulnerabilities")
public String vulnerabilities(){
    return "vulnerabilities";
}

/* SEARCH INJECTION */

@GetMapping("/search-main")
public String search(@RequestParam(required = false) String q, Model model){

    model.addAttribute("query", q);

    return "index";
}

}