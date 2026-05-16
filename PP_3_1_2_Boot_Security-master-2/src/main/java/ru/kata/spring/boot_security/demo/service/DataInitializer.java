package ru.kata.spring.boot_security.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.users.Role;
import ru.kata.spring.boot_security.demo.users.User;


import javax.persistence.EntityManager;
import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final EntityManager entityManager;

    @Autowired
    public DataInitializer(UserService userService, EntityManager entityManager) {
        this.userService = userService;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        Long roleCount = (Long) entityManager.createQuery("select count(r) from Role r").getSingleResult();

        if (roleCount == 0) {
            Role roleAdmin = new Role();
            roleAdmin.setRoleName("ROLE_ADMIN");

            Role roleUser = new Role();
            roleUser.setRoleName("ROLE_USER");
            entityManager.persist(roleAdmin);
            entityManager.persist(roleUser);

            User admin = new User("Иван", "Иванов", "admin@mail.ru", 30);
            admin.setPassword("admin");
            Set<Role> adminRoles = new HashSet<>();
            adminRoles.add(roleAdmin);
            adminRoles.add(roleUser);
            admin.setRoles(adminRoles);

            userService.saveUser(admin);

             User normalUser = new User("Петр", "Петров", "user@mail.ru", 25);
            normalUser.setPassword("user");

            Set<Role> userRoles = new HashSet<>();
            userRoles.add(roleUser);
            normalUser.setRoles(userRoles);

            userService.saveUser(normalUser);

            System.out.println(" База данных успешно инициализирована! Созданы пользователи admin@mail.ru и user@mail.ru");
        }
    }
}