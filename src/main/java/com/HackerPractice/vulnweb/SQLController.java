package com.HackerPractice.vulnweb;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class SQLController {

    private final JdbcTemplate jdbcTemplate;

    public SQLController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/sql")
    public String page(Model model) {
        model.addAttribute("result", "Try normal credentials or SQL payloads.");
        return "sql";
    }

    @PostMapping("/login-sql")
    public String login(
            @RequestParam String username,
            @RequestParam String password,
            Model model) {

        String query = "SELECT id, username, password FROM users WHERE username='"
                + username + "' AND password='" + password + "'";

        model.addAttribute("query", query);
        model.addAttribute("username", username);

        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(query);
            if (!rows.isEmpty()) {
                Number idValue = (Number) rows.get(0).get("id");
                int id = idValue.intValue();
                return "redirect:/business-logic?loginStatus=logined&authHint=use%20sql%20cheet%20sheet&id="
                        + id + "&sqlLink=/sql/user-details?id=" + id;
            }

            model.addAttribute("result", "Invalid login");
        } catch (Exception ex) {
            model.addAttribute("result", "Database error: " + ex.getMessage());
        }

        return "sql";
    }

    @GetMapping("/sql/session")
    public String sqlSession(@RequestParam String id, Model model) {
        model.addAttribute("id", id);

        if (id.contains("'") || id.contains(";")) {
            model.addAttribute("result", "you cant edit this query in MYSQL server");
            model.addAttribute("query", "SELECT username, password FROM users WHERE id=" + id);
            return "sql-session";
        }

        if (!id.matches("\\d+")) {
            model.addAttribute("result", "Invalid id format");
            model.addAttribute("query", "SELECT username, password FROM users WHERE id=" + id);
            return "sql-session";
        }

        String query = "SELECT username, password FROM users WHERE id=" + id;
        model.addAttribute("query", query);

        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(query);
            if (rows.isEmpty()) {
                model.addAttribute("result", "No user found for id=" + id);
                return "sql-session";
            }

            Map<String, Object> row = rows.get(0);
            model.addAttribute("username", String.valueOf(row.get("username")));
            model.addAttribute("password", String.valueOf(row.get("password")));
            model.addAttribute("result", "logined");
        } catch (Exception ex) {
            model.addAttribute("result", "Database error: " + ex.getMessage());
        }

        return "sql-session";
    }

    @GetMapping("/sql/user-details")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> sqlUserDetails(@RequestParam String id) {
        if (id.contains("'") || id.contains(";")) {
            Map<String, Object> blocked = new java.util.HashMap<>();
            blocked.put("error", "you cant edit this query in MYSQL server");
            return ResponseEntity.badRequest().body(blocked);
        }

        String query = "SELECT id, username, password FROM users WHERE id=" + id;
        Map<String, Object> response = new java.util.HashMap<>();
        response.put("query", query);

        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(query);
            response.put("rows", rows);
            response.put("count", rows.size());
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            response.put("error", ex.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

}