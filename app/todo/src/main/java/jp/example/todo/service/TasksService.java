package jp.example.todo.service;

import java.util.List;

import jp.example.todo.entity.Task;
import jp.example.todo.form.TaskForm;

public interface TasksService {
    List<Task> findAll();

    TaskForm get(int id);

    String save(TaskForm form);

    String delete(int id);
}
