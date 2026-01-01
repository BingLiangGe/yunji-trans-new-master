package cn.acheng1314.app.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("help")
public class HelpCenterController {

    @RequestMapping("/lanYa")
    public String index(){
        return "/lanya.html";
    }
}
