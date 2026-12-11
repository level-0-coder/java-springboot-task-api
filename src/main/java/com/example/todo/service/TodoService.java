package com.example.todo.service;

import com.example.todo.models.Todo;
import com.example.todo.repository.TodoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TodoService {
    private static final int PAGE_SIZE = 5;
    @Autowired
    private TodoRepository todoRepository;

    // create
    public Todo createTodo(Todo todo){
        return todoRepository.save(todo);
    }

    // read
    public List<Todo> getAllTodo() {
        return todoRepository.findAll();
    }

    // read
    public Todo getTodoById(Long id){
        return todoRepository.findById(id).orElseThrow(() -> new RuntimeException("Todo Not Found"));
    }

    // update
    public Todo updateTodo(Todo todo) {
        return todoRepository.save(todo);
    }

    // delete
    public void deleteTodo(Long id){
        todoRepository.deleteById(id);
    }

    public Page<Todo> getTodoByPage(int pageNumber) {
        Pageable pageable = PageRequest.of(pageNumber, PAGE_SIZE);
        return todoRepository.findAll(pageable);
    }
}
