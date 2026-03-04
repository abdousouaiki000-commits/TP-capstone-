package ma.projet.service;

import ma.projet.classes.Reservation;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import java.util.List;

public class ReservationService {

    private EntityManagerFactory emf;

    public ReservationService(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public void saveReservation(Reservation reservation) {

        EntityManager em = emf.createEntityManager();

        try {

            em.getTransaction().begin();

            em.persist(reservation);

            em.getTransaction().commit();

        } finally {
            em.close();
        }
    }

    public Reservation findById(Long id) {

        EntityManager em = emf.createEntityManager();

        try {

            return em.find(Reservation.class, id);

        } finally {
            em.close();
        }
    }

    public List<Reservation> findAll() {

        EntityManager em = emf.createEntityManager();

        try {

            return em.createQuery("SELECT r FROM Reservation r", Reservation.class)
                    .getResultList();

        } finally {
            em.close();
        }
    }

    public void deleteReservation(Long id) {

        EntityManager em = emf.createEntityManager();

        try {

            em.getTransaction().begin();

            Reservation r = em.find(Reservation.class, id);

            if (r != null) {
                em.remove(r);
            }

            em.getTransaction().commit();

        } finally {
            em.close();
        }
    }
}