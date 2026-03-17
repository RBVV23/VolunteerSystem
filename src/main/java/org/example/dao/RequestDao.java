package org.example.dao;

import jakarta.persistence.*;
import org.example.model.BaseRequest;
import java.util.List;
import org.example.model.RequestStatus;
import org.example.model.User;
import org.example.model.PickupRequest;
import org.example.model.CdekRequest;
import org.example.model.PodolskRequest;
import org.example.model.Item;
import org.example.model.Role;
import java.util.Map;
import java.util.HashMap;

public class RequestDao {

    private EntityManagerFactory factory;

    public RequestDao() {
        factory = Persistence.createEntityManagerFactory("VolunteerPU");
    }

    public List<BaseRequest> findAll() {
        EntityManager em = factory.createEntityManager();
        try {
            TypedQuery<BaseRequest> query = em.createQuery(
                    "SELECT r FROM BaseRequest r ORDER BY r.createdAt ASC", BaseRequest.class);
            List<BaseRequest> requests = query.getResultList();

            // Принудительно инициализируем коллекции предметов
            for (BaseRequest request : requests) {
                request.getRequestItems().size();
            }

            return requests;
        } finally {
            em.close();
        }
    }

    public List<BaseRequest> search(String text) {
        EntityManager em = factory.createEntityManager();
        try {
            TypedQuery<BaseRequest> query = em.createQuery(
                    "SELECT r FROM BaseRequest r WHERE " +
                            "LOWER(r.requestNumber) LIKE LOWER(:text) OR " +
                            "LOWER(r.comment) LIKE LOWER(:text) " +
                            "ORDER BY r.createdAt ASC", BaseRequest.class);
            query.setParameter("text", "%" + text + "%");
            List<BaseRequest> requests = query.getResultList();

            // Тоже инициализируем коллекции
            for (BaseRequest request : requests) {
                request.getRequestItems().size();
            }

            return requests;
        } finally {
            em.close();
        }
    }

    public void delete(BaseRequest request) {
        EntityManager em = factory.createEntityManager();
        try {
            em.getTransaction().begin();
            BaseRequest managed = em.merge(request);
            em.remove(managed);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public List<BaseRequest> filter(String type, RequestStatus status, User author, User assignee) {

        System.out.println("=== FILTER PARAMS ===");
        System.out.println("type: '" + type + "'");
        System.out.println("status: " + status);
        System.out.println("author: " + (author == null ? "null" : author.getFullName()));
        System.out.println("assignee: " + (assignee == null ? "null" : assignee.getFullName()));

        EntityManager em = factory.createEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("SELECT r FROM BaseRequest r WHERE 1=1");

            // Фильтр по типу (через наследование)
            if (type != null && !"Все".equals(type) && !"".equals(type)) {
                jpql.append(" AND TYPE(r) = :type");
            }

            // Фильтр по статусу
            if (status != null) {
                jpql.append(" AND r.status = :status");
            }

            // Фильтр по автору
            if (author != null) {
                jpql.append(" AND r.createdBy = :author");
            }

            // Фильтр по исполнителю
            if (assignee != null) {
                jpql.append(" AND r.assignedTo = :assignee");
            }

            jpql.append(" ORDER BY r.createdAt ASC");

            TypedQuery<BaseRequest> query = em.createQuery(jpql.toString(), BaseRequest.class);

            // Устанавливаем параметры
            if (type != null && !"Все".equals(type) && !"".equals(type)) {
                Class<?> entityClass = switch (type) {
                    case "PICKUP" -> PickupRequest.class;
                    case "CDEK" -> CdekRequest.class;
                    case "PODOLSK" -> PodolskRequest.class;
                    default -> null;
                };
                if (entityClass != null) {
                    query.setParameter("type", entityClass);
                }
            }

            if (status != null) {
                query.setParameter("status", status);
            }

            if (author != null) {
                query.setParameter("author", author);
            }

            if (assignee != null) {
                query.setParameter("assignee", assignee);
            }

            List<BaseRequest> requests = query.getResultList();

            // Инициализируем коллекции
            for (BaseRequest request : requests) {
                request.getRequestItems().size();
            }

            return requests;
        } finally {
            em.close();
        }
    }

    public List<BaseRequest> findByType(String type) {
        EntityManager em = factory.createEntityManager();
        try {
            String jpql;
            if ("PICKUP".equals(type)) {
                jpql = "SELECT r FROM PickupRequest r ORDER BY r.createdAt ASC";
            } else if ("CDEK".equals(type)) {
                jpql = "SELECT r FROM CdekRequest r ORDER BY r.createdAt ASC";
            } else if ("PODOLSK".equals(type)) {
                jpql = "SELECT r FROM PodolskRequest r ORDER BY r.createdAt ASC";
            } else {
                return findAll();
            }

            TypedQuery<BaseRequest> query = em.createQuery(jpql, BaseRequest.class);
            List<BaseRequest> requests = query.getResultList();

            for (BaseRequest request : requests) {
                request.getRequestItems().size();
            }
            return requests;
        } finally {
            em.close();
        }
    }
    public List<User> findAllAuthors() {
        EntityManager em = factory.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT r.createdBy FROM BaseRequest r WHERE r.createdBy IS NOT NULL",
                    User.class).getResultList();
        } finally {
            em.close();
        }
    }

    public List<User> findAllAssignees() {
        EntityManager em = factory.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT r.assignedTo FROM BaseRequest r WHERE r.assignedTo IS NOT NULL",
                    User.class).getResultList();
        } finally {
            em.close();
        }
    }
    public EntityManagerFactory getFactory() {
        return factory;
    }
    public List<Item> findAllItems() {
        EntityManager em = factory.createEntityManager();
        try {
            return em.createQuery("SELECT i FROM Item i", Item.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }
    public List<User> findAllRequestAdmins() {
        EntityManager em = factory.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT u FROM User u WHERE u.role = :role ORDER BY u.fullName",
                            User.class)
                    .setParameter("role", Role.REQUEST_ADMIN)
                    .getResultList();
        } finally {
            em.close();
        }
    }
    public void update(BaseRequest request) {
        System.out.println("=== DAO.update ===");
        System.out.println("Получен объект с ID: " + request.getId());
        System.out.println("Класс объекта: " + request.getClass().getSimpleName());
        System.out.println("Номер заявки: " + request.getRequestNumber());

        EntityManager em = factory.createEntityManager();
        try {
            em.getTransaction().begin();

            // Пытаемся найти существующую запись
            BaseRequest existing = em.find(BaseRequest.class, request.getId());
            System.out.println("Существующая запись найдена: " + (existing != null));

            if (existing != null) {
                // Удаляем старую версию
                em.remove(existing);
                em.flush();  // принудительно применяем удаление
                System.out.println("Старая запись удалена");
            }

            // Сохраняем новую
            em.merge(request);
            System.out.println("ID после merge: " + request.getId());
            System.out.println("Новая запись сохранена");

            em.getTransaction().commit();
            System.out.println("Транзакция закоммичена");

        } catch (Exception e) {
            System.out.println("ОШИБКА в DAO.update:");
            e.printStackTrace();
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;  // пробрасываем дальше
        } finally {
            em.close();
            System.out.println("=== Конец DAO.update ===");
        }
    }
    public Map<String, Long> getRequestsCountByType() {
        EntityManager em = factory.createEntityManager();
        try {
            List<Object[]> results = em.createQuery(
                    "SELECT TYPE(r), COUNT(r) FROM BaseRequest r GROUP BY TYPE(r)",
                    Object[].class).getResultList();

            Map<String, Long> stats = new HashMap<>();
            for (Object[] result : results) {
                String type = ((Class) result[0]).getSimpleName().replace("Request", "");
                stats.put(type, (Long) result[1]);
            }
            return stats;
        } finally {
            em.close();
        }
    }

    public int getTotalWeight() {
        EntityManager em = factory.createEntityManager();
        try {
            Long result = em.createQuery(
                    "SELECT SUM(ri.quantity * ri.item.weight) FROM RequestItem ri",
                    Long.class).getSingleResult();
            return result != null ? result.intValue() : 0;
        } finally {
            em.close();
        }
    }

    public int getTotalCost() {
        EntityManager em = factory.createEntityManager();
        try {
            Long result = em.createQuery(
                    "SELECT SUM(ri.quantity * ri.item.costPrice) FROM RequestItem ri",
                    Long.class).getSingleResult();
            return result != null ? result.intValue() : 0;
        } finally {
            em.close();
        }
    }

    public double getAverageWeightPerRequest() {
        EntityManager em = factory.createEntityManager();
        try {
            Long totalRequests = em.createQuery("SELECT COUNT(r) FROM BaseRequest r", Long.class)
                    .getSingleResult();
            if (totalRequests == 0) return 0;

            int totalWeight = getTotalWeight();
            return (double) totalWeight / totalRequests;
        } finally {
            em.close();
        }
    }

    public List<User> findAllVolunteers() {
        EntityManager em = factory.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT u FROM User u WHERE u.role = :role ORDER BY u.fullName",
                            User.class)
                    .setParameter("role", Role.VOLUNTEER)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}