package ma.projet.test;

import ma.projet.classes.*;
import ma.projet.service.ReservationService;
import ma.projet.service.SalleService;
import ma.projet.util.PaginationResult;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.OptimisticLockException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestScenarios {

    private final EntityManagerFactory emf;
    private final SalleService salleService;
    private final ReservationService reservationService;

    public TestScenarios(EntityManagerFactory emf, SalleService salleService, ReservationService reservationService) {
        this.emf = emf;
        this.salleService = salleService;
        this.reservationService = reservationService;
    }

    public void runAllTests() {

        System.out.println("\n===== TESTS APPLICATION =====\n");

        testRechercheDisponibilite();
        testRechercheMultiCriteres();
        testPagination();
        testOptimisticLocking();
        testCachePerformance();

        System.out.println("\n===== FIN DES TESTS =====\n");
    }

    private void testRechercheDisponibilite() {

        System.out.println("\n--- TEST 1 : Recherche disponibilité ---");

        LocalDateTime debut = LocalDateTime.now().plusDays(1).withHour(9);
        LocalDateTime fin = debut.plusHours(3);

        List<Salle> salles = salleService.findAvailableRooms(debut, fin);

        System.out.println("Salles disponibles : " + salles.size());

        for (Salle s : salles) {
            System.out.println(
                    s.getNom() +
                            " | capacité=" + s.getCapacite() +
                            " | bâtiment=" + s.getBatiment()
            );
        }
    }

    private void testRechercheMultiCriteres() {

        System.out.println("\n--- TEST 2 : Recherche multi critères ---");

        Map<String,Object> criteres = new HashMap<>();

        criteres.put("capaciteMin",20);
        criteres.put("batiment","Batiment A");

        List<Salle> salles = salleService.searchRooms(criteres);

        for(Salle s : salles){

            System.out.println(
                    s.getNom() +
                            " | capacité=" + s.getCapacite() +
                            " | bâtiment=" + s.getBatiment()
            );
        }
    }

    private void testPagination(){

        System.out.println("\n--- TEST 3 : Pagination ---");

        int pageSize = 5;

        int totalPages = salleService.getTotalPages(pageSize);

        for(int page = 1 ; page <= totalPages ; page++){

            List<Salle> salles = salleService.getPaginatedRooms(page,pageSize);

            System.out.println("\nPage " + page);

            for(Salle s : salles){

                System.out.println(
                        s.getNom() +
                                " | capacité=" + s.getCapacite()
                );
            }
        }

        long totalItems = salleService.countRooms();

        List<Salle> firstPage = salleService.getPaginatedRooms(1,pageSize);

        PaginationResult<Salle> result =
                new PaginationResult<>(firstPage,1,pageSize,totalItems);

        System.out.println("Total pages : " + result.getTotalPages());
        System.out.println("Total éléments : " + result.getTotalItems());
    }

    private void testOptimisticLocking(){

        System.out.println("\n--- TEST 4 : Optimistic Locking ---");

        EntityManager em = emf.createEntityManager();

        Reservation reservation;

        try{

            reservation = em.createQuery(
                            "SELECT r FROM Reservation r",Reservation.class)
                    .setMaxResults(1)
                    .getSingleResult();

        }finally{
            em.close();
        }

        Long id = reservation.getId();

        EntityManager em1 = emf.createEntityManager();
        EntityManager em2 = emf.createEntityManager();

        try{

            em1.getTransaction().begin();
            em2.getTransaction().begin();

            Reservation r1 = em1.find(Reservation.class,id);
            Reservation r2 = em2.find(Reservation.class,id);

            r1.setMotif("Modification utilisateur 1");

            em1.merge(r1);
            em1.getTransaction().commit();

            r2.setMotif("Modification utilisateur 2");

            em2.merge(r2);
            em2.getTransaction().commit();

        }catch(OptimisticLockException e){

            System.out.println("Conflit Optimistic Lock détecté");

        }finally{

            em1.close();
            em2.close();
        }
    }

    private void testCachePerformance(){

        System.out.println("\n--- TEST 5 : Cache performance ---");

        emf.getCache().evictAll();

        long start = System.currentTimeMillis();

        for(int i=0;i<50;i++){

            EntityManager em = emf.createEntityManager();

            try{

                Salle salle = em.find(Salle.class,1L);

                salle.getEquipements().size();

            }finally{
                em.close();
            }
        }

        long end = System.currentTimeMillis();

        System.out.println("Temps execution : " + (end-start) + " ms");
    }

}