package com.example.javasampleapp;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class ColorController {

    @GetMapping(value = "/red", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public String redPage() {
        return page("Red", "#ff5555");
    }

    @GetMapping(value = "/green", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public String greenPage() {
        return page("Green", "#55ff55");
    }

    @GetMapping(value = "/blue", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public String bluePage() {
        return page("Blue", "#5555ff");
    }

    private String page(String colorName, String backgroundColor) {
        return "<!DOCTYPE html>"
                + "<html lang=\"en\">"
                + "<head><meta charset=\"UTF-8\"><title>" + colorName + " Page</title>"
                + "<style>body { margin: 0; font-family: Arial, sans-serif; background: " + backgroundColor + "; color: #111; display: flex; align-items: center; justify-content: center; height: 100vh; }</style>"
                + "</head>"
                + "<body><div style=\"text-align:center;\"><h1>" + colorName + " Page</h1><p>URL: <strong>" + colorName.toLowerCase() + "</strong></p></div></body>"
                + "</html>";
    }
}
