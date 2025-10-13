package jp.example.todo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jp.example.todo.Messages;
import jp.example.todo.entity.Task;
import jp.example.todo.form.TaskForm;
import jp.example.todo.repository.TasksRepository;

@Service
public class TasksServiceImpl implements TasksService {
    @Autowired
    private TasksRepository repository;

    @Override
    public List<Task> findAll() {
        return repository.findAll();
    }

    @Override
    public TaskForm get(int id) {
        return fromEntity(repository.findById(id));
    }

    @Override
    @Transactional
    public String save(TaskForm form) {
        final Task task = toEntity(form);
        if (form.getId() != 0) {
            if (repository.update(task) == 1) {
                return Messages.UPDATE_COMPLETE;
            }
            throw new OptimisticLockingFailureException("failed to updating task: " + form.getId());
        } else {
            repository.create(task);
            return Messages.SAVE_COMPLETE;
        }
    }

    @Override
    @Transactional
    public String delete(int id) {
        repository.destroy(id);
        return Messages.DELETE_COMPLEATE;
    }

    private static TaskForm fromEntity(Task task) {
        TaskForm form = new TaskForm();
        form.setId(task.getId());
        form.setTitle(task.getTitle());
        form.setDescription(task.getDescription());
        form.setDeadline(task.getDeadline());
        form.setStatus(task.getStatus());
        form.setUpdatedAt(task.getUpdatedAt());
        return form;
    }

    private static Task toEntity(TaskForm form) {
        Task task = new Task();
        task.setId(form.getId());
        task.setTitle(form.getTitle());
        task.setDescription(form.getDescription());
        task.setDeadline(form.getDeadline());
        task.setStatus(form.getStatus());
        task.setUpdatedAt(form.getUpdatedAt());
        return task;
    }
}
