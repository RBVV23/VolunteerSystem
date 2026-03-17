package org.example.dao;

import jakarta.persistence.*;
import org.example.model.User;
import java.util.List;
import java.util.Optional;

public class UserDaoImpl implements UserDao {

    private EntityManagerFactory factory;

    public UserDaoImpl() {
        factory = Persistence.createEntityManagerFactory("VolunteerPU");
    }

    @Override
    public Optional<User> findByLogin(String login) {
        EntityManager em = factory.createEntityManager();
        try {
            TypedQuery<User> query = em.createQuery(
                    "SELECT u FROM User u WHERE u.login = :login", User.class);
            query.setParameter("login", login);
            return Optional.ofNullable(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<User> findByLoginAndPassword(String login, String password) {
        EntityManager em = factory.createEntityManager();
        try {
            TypedQuery<User> query = em.createQuery(
                    "SELECT u FROM User u WHERE u.login = :login AND u.password = :password",
                    User.class);
            query.setParameter("login", login);
            query.setParameter("password", password);
            return Optional.ofNullable(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }

    @Override
    public List<User> findAll() {
        EntityManager em = factory.createEntityManager();
        try {
            TypedQuery<User> query = em.createQuery("SELECT u FROM User u", User.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public void save(User user) {
        EntityManager em = factory.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(user);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    @Override
    public void update(User user) {
        EntityManager em = factory.createEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(user);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    @Override
    public void delete(User user) {
        EntityManager em = factory.createEntityManager();
        try {
            em.getTransaction().begin();
            User managedUser = em.merge(user);
            em.remove(managedUser);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }
}