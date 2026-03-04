package ma.projet.service;

import ma.projet.classes.Salle;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class SalleService {

    private EntityManagerFactory emf;

    public SalleService(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public List<Salle> findAvailableRooms(LocalDateTime debut, LocalDateTime fin) {

        EntityManager em = emf.createEntityManager();

        try {

            String jpql =
                    "SELECT s FROM Salle s " +
                            "WHERE s.id NOT IN (" +
                            "SELECT r.salle.id FROM Reservation r " +
                            "WHERE r.dateDebut < :fin " +
                            "AND r.dateFin > :debut)";

            TypedQuery<Salle> query = em.createQuery(jpql, Salle.class);

            query.setParameter("debut", debut);
            query.setParameter("fin", fin);

            return query.getResultList();

        } finally {
            em.close();
        }
    }

    public List<Salle> searchRooms(Map<String, Object> criteres) {

        EntityManager em = emf.createEntityManager();

        try {

            String jpql = "SELECT s FROM Salle s WHERE 1=1";

            if (criteres.containsKey("capaciteMin")) {
                jpql += " AND s.capacite >= :capaciteMin";
            }

            if (criteres.containsKey("capaciteMax")) {
                jpql += " AND s.capacite <= :capaciteMax";
            }

            if (criteres.containsKey("batiment")) {
                jpql += " AND s.batiment = :batiment";
            }

            TypedQuery<Salle> query = em.createQuery(jpql, Salle.class);

            if (criteres.containsKey("capaciteMin")) {
                query.setParameter("capaciteMin", criteres.get("capaciteMin"));
            }

            if (criteres.containsKey("capaciteMax")) {
                query.setParameter("capaciteMax", criteres.get("capaciteMax"));
            }

            if (criteres.containsKey("batiment")) {
                query.setParameter("batiment", criteres.get("batiment"));
            }

            return query.getResultList();

        } finally {
            em.close();
        }
    }

    public List<Salle> getPaginatedRooms(int page, int pageSize) {

        EntityManager em = emf.createEntityManager();

        try {

            return em.createQuery("SELECT s FROM Salle s", Salle.class)
                    .setFirstResult((page - 1) * pageSize)
                    .setMaxResults(pageSize)
                    .getResultList();

        } finally {
            em.close();
        }
    }

    public long countRooms() {

        EntityManager em = emf.createEntityManager();

        try {

            return em.createQuery("SELECT COUNT(s) FROM Salle s", Long.class)
                    .getSingleResult();

        } finally {
            em.close();
        }
    }

    public int getTotalPages(int pageSize) {

        long total = countRooms();

        return (int) Math.ceil((double) total / pageSize);
    }
}