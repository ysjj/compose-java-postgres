package jp.example.todo.repository;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import jp.example.todo.entity.Task;
import jp.example.todo.mapper.TasksMapper;

@Repository
public class TasksRepository {
    @Autowired
    private TasksMapper mapper;

    public List<Task> findAll() {
        return mapper.findAll();
    }

    public Task findById(int id) {
        return mapper.findById(id);
    }

    public void create(Task task) {
        mapper.create(task);
    }

    public int update(Task task) {
        return mapper.update(task);
    }

    public int destroy(int id) {
        return mapper.destroy(id);
    }
}
