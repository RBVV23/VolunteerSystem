package org.example;

import jakarta.persistence.*;
import org.example.model.Item;

public class TestItemsDB {
    public static void main(String[] args) {
        EntityManagerFactory factory = Persistence.createEntityManagerFactory("VolunteerPU");
        EntityManager em = factory.createEntityManager();

        try {
            em.getTransaction().begin();

            // Очищаем старые данные
            em.createQuery("DELETE FROM RequestItem").executeUpdate(); // сначала связи
//            em.createQuery("DELETE FROM Request_old").executeUpdate();     // потом заявки
            em.createQuery("DELETE FROM Item").executeUpdate();        // потом предметы

            // Создаем справочник предметов
            Item item1 = new Item("Стандарт", "Стандартная аптечка, красный скотч", 1, 1750);
            Item item2 = new Item("Нефопам", "Аптечка с нефопамом, желтый скотч", 1, 2000);
            Item item3 = new Item("Мечта", "Аптечка в максимальной комплектации, зеленый скотч", 1, 2670);
            Item item4 = new Item("Спанкер", "Большой штурмовой медицинский рюкзак", 12, 18000);
            Item item5 = new Item("Лайт", "Маленький штурмовой медицинский рюкзак", 8, 12000);
            Item item6 = new Item("Рюкзак", "Большой медицинский рюкзак фельдшера", 18, 22000);
            Item item7 = new Item("Анютка", "Эвакуационная тележка", 15, 15000);
            Item item8 = new Item("Волокуша", "Носилки-волокуши", 2, 1700);
            Item item9 = new Item("Набор д/дых.", "Набор для поддержки дыхания, синий скотч", 1, 2000);


            em.persist(item1);
            em.persist(item2);
            em.persist(item3);
            em.persist(item4);
            em.persist(item5);
            em.persist(item6);
            em.persist(item7);
            em.persist(item8);
            em.persist(item9);

            em.getTransaction().commit();

            System.out.println("✅ Справочник предметов создан");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            em.close();
            factory.close();
        }
    }
}