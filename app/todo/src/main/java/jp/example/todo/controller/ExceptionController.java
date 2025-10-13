package jp.example.todo.controller;

import org.springframework.dao.DataAccessException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import jp.example.todo.Messages;

@ControllerAdvice
public class ExceptionController {
    @ExceptionHandler(DataAccessException.class)
    public String handleException(DataAccessException ex, Model model) {
        model.addAttribute("message", Messages.DATA_ACCESS_ERROR);
        return "error";
    }
}
