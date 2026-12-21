package com.todo;

import software.amazon.awscdk.App;

public class TodoApp {
    public static void main(final String[] args) {
        App app = new App();
        new TodoStack(app, "TodoStack");

        app.synth();
    }
}