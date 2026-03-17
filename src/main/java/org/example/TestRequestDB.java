package org.example;

import jakarta.persistence.*;
import org.example.model.*;
import java.time.LocalDate;

public class TestRequestDB {
    public static void main(String[] args) {
        EntityManagerFactory factory = Persistence.createEntityManagerFactory("VolunteerPU");
        EntityManager em = factory.createEntityManager();

        try {
            em.getTransaction().begin();

            // ===== СОЗДАНИЕ НОВЫХ =====
            // Находим пользователей
            User zoya = em.createQuery("SELECT u FROM User u WHERE u.login = 'zoya'", User.class)
                    .getSingleResult();

            User lena = em.createQuery("SELECT u FROM User u WHERE u.login = 'lena'", User.class)
                    .getSingleResult();

            User sveta = em.createQuery("SELECT u FROM User u WHERE u.login = 'sveta'", User.class)
                    .getSingleResult();

            User marina = em.createQuery("SELECT u FROM User u WHERE u.login = 'marina'", User.class)
                    .getSingleResult();

            User igor = em.createQuery("SELECT u FROM User u WHERE u.login = 'igor'", User.class)
                    .getSingleResult();

            User natasha = em.createQuery("SELECT u FROM User u WHERE u.login = 'natasha'", User.class)
                    .getSingleResult();

            // Находим предметы из справочника
            Item standart = em.createQuery("SELECT i FROM Item i WHERE i.name = 'Стандарт'", Item.class)
                    .getSingleResult();
            Item nefopam = em.createQuery("SELECT i FROM Item i WHERE i.name = 'Нефопам'", Item.class)
                    .getSingleResult();
            Item mechta = em.createQuery("SELECT i FROM Item i WHERE i.name = 'Мечта'", Item.class)
                    .getSingleResult();
            Item spanker = em.createQuery("SELECT i FROM Item i WHERE i.name = 'Спанкер'", Item.class)
                    .getSingleResult();
            Item spanker_lite = em.createQuery("SELECT i FROM Item i WHERE i.name = 'Лайт'", Item.class)
                    .getSingleResult();
            Item backpack = em.createQuery("SELECT i FROM Item i WHERE i.name = 'Рюкзак'", Item.class)
                    .getSingleResult();
            Item anyutka = em.createQuery("SELECT i FROM Item i WHERE i.name = 'Анютка'", Item.class)
                    .getSingleResult();
            Item volokusha = em.createQuery("SELECT i FROM Item i WHERE i.name = 'Волокуша'", Item.class)
                    .getSingleResult();
            Item nabor_dyh = em.createQuery("SELECT i FROM Item i WHERE i.name = 'Набор д/дых.'", Item.class)
                    .getSingleResult();

            // Создаем заявки
            PickupRequest request1 = new PickupRequest("2314-1001", "Заберет Женя Б.",
                    RequestStatus.COMPLETED, zoya);
            request1.setCreatedAt(LocalDate.of(2026, 3, 9));
            request1.addItem(standart, 20);
            request1.addItem(spanker, 1);
            request1.addItem(spanker_lite, 1);
//            request1.setAssignedTo(igor);

            CdekRequest request2 = new CdekRequest(
                    "2314-1002",
                    "-",
                    RequestStatus.COMPLETED,
                    zoya,
                    "И***ов И.О.",              // recipientName
                    "+7605***1002",              // recipientPhone
                    "Курская область, Рыльск, RYL1"  // cdekAddress (можно уточнить)
            );
            request2.setCreatedAt(LocalDate.of(2026, 3, 9));
            request2.addItem(nefopam, 100);
//            request2.setAssignedTo(igor);

            PodolskRequest request3 = new PodolskRequest(
                    "2314-1003",
                    "Позывной Байкал; +7615***1003",
                    RequestStatus.COMPLETED,
                    zoya,
                    "ДНР, Ясиноватая, *** мсп, мед. рота"  // deliveryAddress
//                    "Лена П."                                       // courierName
            );
            request3.setCreatedAt(LocalDate.of(2026, 3, 9));
            request3.addItem(anyutka, 2);
            request3.addItem(volokusha, 4);
            request3.setAssignedTo(igor);

            PickupRequest request4 = new PickupRequest("1911-3001", "От Нотариусов России",
                    RequestStatus.COMPLETED, lena);
            request4.setCreatedAt(LocalDate.of(2026, 3, 10));
            request4.addItem(anyutka, 2);
            request4.addItem(backpack, 1);
            request4.addItem(spanker, 2);
            request4.addItem(spanker_lite, 3);
            request4.setAssignedTo(igor);

            CdekRequest request5 = new CdekRequest(
                    "1911-3002",
                    "-",
                    RequestStatus.COMPLETED,
                    lena,
                    "И***ов И.О.",              // recipientName
                    "+7605***1002",              // recipientPhone
                    "Курская область, Щебекино, SHEB1"  // cdekAddress (можно уточнить)
            );
            request5.setCreatedAt(LocalDate.of(2026, 3, 10));
            request5.addItem(standart, 40);
            request5.addItem(nefopam, 40);
            request5.addItem(mechta, 20);

            PodolskRequest request6 = new PodolskRequest(
                    "1911-3003",
                    "Позывной Алтай; +7615***3003",
                    RequestStatus.COMPLETED,
                    lena,
                    "ДНР, Макеевка, ** артдивизион, фельдшерский пункт"  // deliveryAddress
//                    "Лена П."                                       // courierName
            );
            request6.addItem(mechta, 15);
            request6.addItem(backpack, 3);
            request6.addItem(nabor_dyh, 4);

//            __________

            PickupRequest request7 = new PickupRequest("8384-5001", "Заберет Иван С.",
                    RequestStatus.COMPLETED, sveta);
            request7.setCreatedAt(LocalDate.of(2026, 3, 11));
            request7.addItem(mechta, 30);
            request7.addItem(spanker, 4);
            request7.addItem(backpack, 1);
//            request1.setAssignedTo(igor);

            CdekRequest request8 = new CdekRequest(
                    "8384-5002",
                    "-",
                    RequestStatus.COMPLETED,
                    sveta,
                    "С****ов И.О.",              // recipientName
                    "+7605***2003",              // recipientPhone
                    "Курская область, Рыльск, RYL1"  // cdekAddress (можно уточнить)
            );
            request8.setCreatedAt(LocalDate.of(2026, 3, 11));
            request8.addItem(nefopam, 80);
            request8.addItem(nabor_dyh, 10);
//            request8.setAssignedTo(igor);

            PodolskRequest request9 = new PodolskRequest(
                    "6721-0103",
                    "Позывной Амур; +7615***3004",
                    RequestStatus.COMPLETED,
                    marina,
                    "ДНР, Северск, *** тб, мед. взвод"  // deliveryAddress
//                    "Лена П."                                       // courierName
            );
            request9.setCreatedAt(LocalDate.of(2026, 3, 12));
            request9.addItem(anyutka, 2);
            request9.addItem(volokusha, 4);
//            request9.setAssignedTo(igor);

            PickupRequest request10 = new PickupRequest("6721-0104", "От жителей СВАО",
                    RequestStatus.COMPLETED, marina);
            request10.setCreatedAt(LocalDate.of(2026, 3, 12));
            request10.addItem(anyutka, 3);
            request10.addItem(backpack, 2);
            request10.addItem(spanker, 1);
            request10.addItem(standart, 15);
//            request10.setAssignedTo(igor);

            CdekRequest request11 = new CdekRequest(
                    "1911-3008",
                    "-",
                    RequestStatus.COMPLETED,
                    lena,
                    "К***ов И.О.",              // recipientName
                    "+7615***5006",              // recipientPhone
                    "Брянская область, Брянск, BRK25"  // cdekAddress (можно уточнить)
            );
            request11.setCreatedAt(LocalDate.of(2026, 3, 13));
            request11.addItem(standart, 30);
            request11.addItem(nefopam, 30);
            request11.addItem(mechta, 10);

            PodolskRequest request12 = new PodolskRequest(
                    "1911-3004",
                    "Позывной Енисей; +7615***6001",
                    RequestStatus.COMPLETED,
                    lena,
                    "ДНР, Красногоровка, ** отд. разведрота"  // deliveryAddress
//                    "Лена П."                                       // courierName
            );
            request12.addItem(mechta, 15);
            request12.addItem(backpack, 3);
            request12.addItem(anyutka, 2);
            request12.addItem(volokusha, 4);


            // Сохраняем
            em.persist(request1);
            em.persist(request2);
            em.persist(request3);
            em.persist(request4);
            em.persist(request5);
            em.persist(request6);
            em.persist(request7);
            em.persist(request8);
            em.persist(request9);
            em.persist(request10);
            em.persist(request11);
            em.persist(request12);

            em.getTransaction().commit();

            System.out.println("✅ Старые заявки удалены, создано 12 новых тестовых заявок с предметами");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            em.close();
            factory.close();
        }
    }
}