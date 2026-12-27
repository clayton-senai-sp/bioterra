package br.com.bioterra.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login(Model model){
        return "login";
    }

    @GetMapping("/acesso-negado")
    public String acessoNegado() { return "acesso-negado"; }


}
