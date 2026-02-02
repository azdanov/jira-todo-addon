package dev.azdanov.todo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class IframeController {

  @GetMapping("{path:^(?!api|assets)[^\\.]*}/**")
  public String handleForward() {
    return "forward:/";
  }

  @GetMapping("/issue-content")
  public String handleIframe() {
    return "index";
  }
}
