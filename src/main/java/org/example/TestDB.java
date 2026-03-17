package org.example;

import jakarta.persistence.*;
import org.example.model.Role;
import org.example.model.User;

public class TestDB {
    public static void main(String[] args) {
        EntityManagerFactory factory = null;
        EntityManager em = null;

        try {
            System.out.println("Подключаемся к базе...");
            factory = Persistence.createEntityManagerFactory("VolunteerPU");
            em = factory.createEntityManager();

            em.getTransaction().begin();

            // Проверяем, есть ли уже пользователи
            Long count = em.createQuery("SELECT COUNT(u) FROM User u", Long.class).getSingleResult();

            if (count == 0) {
                // Создаем пользователей с УНИКАЛЬНЫМИ логинами
                User requestAdmin1 = new User("zoya", "z123", "Зоя (заявки)", Role.REQUEST_ADMIN);
                User requestAdmin2 = new User("lena", "l123", "Лена (заявки)", Role.REQUEST_ADMIN);
                User requestAdmin3 = new User("sveta", "s123", "Света (заявки)", Role.REQUEST_ADMIN);
                User requestAdmin4 = new User("marina", "m123", "Марина (заявки)", Role.REQUEST_ADMIN);
                User dutyAdmin1 = new User("igor", "i12345", "Игорь (дежурный)", Role.DUTY_ADMIN);
                User dutyAdmin2 = new User("natasha", "n12345", "Наташа (дежурный)", Role.DUTY_ADMIN);
                User volunteer1 = new User("mikhail", "111", "Михаил", Role.VOLUNTEER);
                User volunteer2 = new User("petr", "111", "Петр", Role.VOLUNTEER);
                User volunteer3 = new User("vladimir", "111", "Владимир", Role.VOLUNTEER);
                User volunteer4 = new User("dima", "111", "Дима", Role.VOLUNTEER);
                User volunteer5 = new User("anya", "111", "Аня", Role.VOLUNTEER);
                User volunteer6 = new User("yulya", "111", "Юля", Role.VOLUNTEER);
                User volunteer7 = new User("alena", "111", "Алена", Role.VOLUNTEER);
                User volunteer8 = new User("ira", "111", "Ира", Role.VOLUNTEER);

                // Сохраняем
                em.persist(requestAdmin1);
                em.persist(requestAdmin2);
                em.persist(requestAdmin3);
                em.persist(requestAdmin4);
                em.persist(dutyAdmin1);
                em.persist(dutyAdmin2);
                em.persist(volunteer1);
                em.persist(volunteer2);
                em.persist(volunteer3);
                em.persist(volunteer4);
                em.persist(volunteer5);
                em.persist(volunteer6);
                em.persist(volunteer7);
                em.persist(volunteer8);

                System.out.println("✅ Успех! Создано пользователей: 14");
            } else {
                System.out.println("⏭️ Пользователи уже существуют, пропускаем создание");
            }

            em.getTransaction().commit();

        } catch (Exception e) {
            System.out.println("❌ Ошибка:");
            e.printStackTrace();
        } finally {
            if (em != null) em.close();
            if (factory != null) factory.close();
        }
    }
}