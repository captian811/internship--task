package com.railse.hiring.workforcemgmt;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.railse.hiring.workforcemgmt.model.*;
import com.railse.hiring.workforcemgmt.repository.InMemoryTaskRepository;

@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean
    CommandLineRunner seed(InMemoryTaskRepository repo) {
        return args -> {
            // Seed a couple of tasks for demo
            TaskManagement t1 = new TaskManagement();
            t1.setReferenceId(201L);
            t1.setReferenceType(ReferenceType.ENTITY);
            t1.setTask(Task.GENERIC);
            t1.setAssigneeId(1L);
            t1.setStatus(TaskStatus.ASSIGNED);
            t1.setPriority(Priority.MEDIUM);
            t1.setDescription("Seed: ENTITY 201 assigned to user 1");
            repo.save(t1);

            TaskManagement t2 = new TaskManagement();
            t2.setReferenceId(201L);
            t2.setReferenceType(ReferenceType.ENTITY);
            t2.setTask(Task.GENERIC);
            t2.setAssigneeId(2L);
            t2.setStatus(TaskStatus.ASSIGNED);
            t2.setPriority(Priority.LOW);
            t2.setDescription("Seed: ENTITY 201 assigned to user 2");
            repo.save(t2);

            TaskManagement t3 = new TaskManagement();
            t3.setReferenceId(202L);
            t3.setReferenceType(ReferenceType.ENTITY);
            t3.setTask(Task.GENERIC);
            t3.setAssigneeId(2L);
            t3.setStatus(TaskStatus.STARTED);
            t3.setPriority(Priority.HIGH);
            t3.setDescription("Seed: ENTITY 202 started by user 2");
            repo.save(t3);
        };
    }
}
