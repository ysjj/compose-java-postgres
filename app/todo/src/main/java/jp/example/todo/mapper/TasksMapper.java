package jp.example.todo.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import jp.example.todo.entity.Task;

@Mapper
public interface TasksMapper {
    List<Task> findAll();

    Task findById(int id);

    void create(Task task);

    int update(Task task);

    int destroy(int id);
}
