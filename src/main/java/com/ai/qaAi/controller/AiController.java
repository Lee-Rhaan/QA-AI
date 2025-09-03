package com.ai.qaAi.controller;

import com.ai.qaAi.dto.AIServiceResponse;
import com.ai.qaAi.service.AiService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AiController {

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("question", "");
        model.addAttribute("response", null);
        return "index";
    }

    @PostMapping("/ask")
    public String askQuestion(@RequestParam("question") String question, Model model) throws Exception {
        AIServiceResponse response = AiService.openConnection(question);

        model.addAttribute("question", question);
        model.addAttribute("response", response);
        return "index";
    }
}

