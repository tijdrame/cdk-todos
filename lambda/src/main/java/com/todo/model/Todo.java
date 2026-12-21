package com.todo.model;

import lombok.Data;

@Data
public class Todo {
    public String id;
    public String title;
    public boolean completed;
    public String createdAt;

    
}