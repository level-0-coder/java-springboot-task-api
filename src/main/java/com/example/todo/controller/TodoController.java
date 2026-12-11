package com.example.todo.controller;

import com.example.todo.models.Todo;
import com.example.todo.service.TodoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/todo")
public class TodoController {
    @Autowired
    private TodoService todoService;

    // create
    @PostMapping("/create")
    ResponseEntity<Todo> createTodo(@RequestBody Todo todo){
        Todo createdTodo = todoService.createTodo(todo);
        return new ResponseEntity<>(createdTodo, HttpStatus.OK);
    }

    // read
    @GetMapping()
    ResponseEntity<List<Todo>> getAllTodo(){
        return new ResponseEntity<>(todoService.getAllTodo(), HttpStatus.OK);
    }

    // read
    @GetMapping("/id/{id}")
    ResponseEntity<Todo> getTodoById(@PathVariable Long id){
        try{
            Todo todo = todoService.getTodoById(id);
            System.out.println(todo);
            return new ResponseEntity<>(todo, HttpStatus.OK);
        } catch (RuntimeException exception){
            return new ResponseEntity<>((HttpHeaders) null, HttpStatus.NOT_FOUND);
        }
    }

    // update
    @PutMapping()
    ResponseEntity<Todo> updateTodo(@RequestBody Todo todo){
        return new ResponseEntity<>(todoService.updateTodo(todo), HttpStatus.OK);
    }

    // update
    @PatchMapping("/update/{id}")
    ResponseEntity<Todo> updateTodoUsingPatch(@RequestBody Todo todo, @PathVariable Long id){
        Todo existingTodo = todoService.getTodoById(id);
        if(todo.getTitle() != null){
            existingTodo.setTitle(todo.getTitle());
        }
        if(todo.getDescription() != null){
            existingTodo.setDescription(todo.getDescription());
        }
        if(todo.isCompleted() != existingTodo.isCompleted()){
            existingTodo.setCompleted(todo.isCompleted());
        }
        return new ResponseEntity<>(todoService.updateTodo(existingTodo), HttpStatus.OK);
    }

    // delete
    @DeleteMapping("/delete")
    void deleteTodo(@RequestParam Long id){
        todoService.deleteTodo(id);
    }

    // pagination
    @GetMapping("/page")
    ResponseEntity<Page<Todo>> getTodoByPage(@RequestParam int pageNumber){
        return new ResponseEntity<>(todoService.getTodoByPage(pageNumber), HttpStatus.OK);
    }

    // just testing stuffs
    @GetMapping("/user")
    String createUser(@RequestParam String name, @RequestParam String password){
        return "user with name " + name + " and password " + password;
    }

    @PostMapping("/user")
    String createUser(@RequestBody String body){
        return body;
    }

    @PutMapping("/id/{id}")
    String modifyTodo(@PathVariable Long id, @RequestBody String body){
        return "todo with id " + id + "\n" +
                body;
    }
}
