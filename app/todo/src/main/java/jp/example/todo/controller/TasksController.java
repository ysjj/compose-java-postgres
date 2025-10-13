package jp.example.todo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jp.example.todo.form.TaskForm;
import jp.example.todo.service.TasksService;

@RequestMapping("/tasks")
@Controller
public class TasksController {
    @Autowired
    private TasksService service;

    @GetMapping("")
    public String index(Model model) {
        model.addAttribute("tasks", service.findAll());
        return "tasks/index";
    }

    @GetMapping("/new")
    public String newly(Model model) {
        model.addAttribute("task", new TaskForm());
        return "tasks/edit";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable int id, Model model) {
        model.addAttribute("task", service.get(id));
        return "tasks/edit";
    }

    @GetMapping({"/confirm", "/{id}/confirm"})
    public String confirm(@ModelAttribute("task") @Valid TaskForm form, BindingResult result) {
        if (result.hasErrors()) {
            return "tasks/edit";
        }
        return "tasks/confirm";
    }

    @GetMapping({"/backToEdit", "/{id}/backToEdit"})
    public String backToEdit(@ModelAttribute("task") TaskForm form) {
        return "tasks/edit";
    }

    @PostMapping("")
    public String create(@ModelAttribute("task") @Valid TaskForm form, BindingResult result, RedirectAttributes attributes) {
        if (result.hasErrors()) {
            return "tasks/edit";
        }

        attributes.addFlashAttribute("message", service.save(form));
        return "redirect:/tasks/complete";
    }

    @PostMapping("/{id}")
    public String update(@ModelAttribute("task") @Valid TaskForm form, BindingResult result, RedirectAttributes attributes) {
        return create(form, result, attributes);
    }

    @GetMapping("/{id}/confirmDelete")
    public String confirmDelete(@PathVariable int id, Model model) {
        model.addAttribute("task", service.get(id));
        return "tasks/confirmDelete";
    }

    @DeleteMapping("/{id}")
    public String destroy(@PathVariable int id, RedirectAttributes attributes) {
        attributes.addFlashAttribute("message", service.delete(id));
        return "redirect:/tasks/complete";
    }

    @GetMapping("/complete")
    public String complete() {
        return "tasks/complete";
    }

    @Autowired
    private HttpServletRequest request;

    @ModelAttribute("resourcePath")
    private String resourcePath() {
        final String path = request.getRequestURI();
        return path.substring(0, path.lastIndexOf('/'));
    }
}
