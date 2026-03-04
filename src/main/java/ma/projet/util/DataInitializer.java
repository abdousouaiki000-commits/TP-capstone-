package ma.projet.util;

import ma.projet.classes.Equipement;
import ma.projet.classes.Reservation;
import ma.projet.classes.Salle;
import ma.projet.classes.StatutReservation;
import ma.projet.classes.Utilisateur;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import java.time.LocalDateTime;
import java.util.Random;

public class DataInitializer {

    private final EntityManagerFactory emf;
    private final Random random = new Random();

    public DataInitializer(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public void initializeData() {

        EntityManager em = emf.createEntityManager();

        try {

            em.getTransaction().begin();

            Equipement[] equipements = createEquipements(em);
            Utilisateur[] utilisateurs = createUtilisateurs(em);
            Salle[] salles = createSalles(em, equipements);

            createReservations(em, utilisateurs, salles);

            em.getTransaction().commit();

            System.out.println("Jeu de données initialisé avec succès !");

        } catch (Exception e) {

            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            e.printStackTrace();

        } finally {

            em.close();
        }
    }

    private Equipement[] createEquipements(EntityManager em) {

        Equipement[] equipements = new Equipement[5];

        equipements[0] = new Equipement("Projecteur", "Projecteur HD");
        equipements[0].setReference("PROJ-001");

        equipements[1] = new Equipement("Tableau blanc", "Tableau magnétique");
        equipements[1].setReference("TAB-001");

        equipements[2] = new Equipement("WiFi", "Connexion Internet");
        equipements[2].setReference("WIFI-001");

        equipements[3] = new Equipement("Microphone", "Micro sans fil");
        equipements[3].setReference("MIC-001");

        equipements[4] = new Equipement("Climatisation", "Climatisation centrale");
        equipements[4].setReference("CLIM-001");

        for (Equipement e : equipements) {
            em.persist(e);
        }

        return equipements;
    }

    private Utilisateur[] createUtilisateurs(EntityManager em) {

        Utilisateur[] utilisateurs = new Utilisateur[10];

        for (int i = 0; i < utilisateurs.length; i++) {

            Utilisateur u = new Utilisateur(
                    "Nom" + i,
                    "Prenom" + i,
                    "user" + i + "@example.com"
            );

            u.setTelephone("060000000" + i);
            u.setDepartement("Departement " + (i % 3));

            em.persist(u);

            utilisateurs[i] = u;
        }

        return utilisateurs;
    }

    private Salle[] createSalles(EntityManager em, Equipement[] equipements) {

        Salle[] salles = new Salle[5];

        for (int i = 0; i < salles.length; i++) {

            Salle s = new Salle("Salle " + (i + 1), 10 + i * 5);

            s.setDescription("Salle de réunion");
            s.setBatiment("Batiment A");
            s.setEtage(i + 1);
            s.setNumero("A" + (i + 1));

            s.addEquipement(equipements[random.nextInt(equipements.length)]);
            s.addEquipement(equipements[random.nextInt(equipements.length)]);

            em.persist(s);

            salles[i] = s;
        }

        return salles;
    }

    private void createReservations(EntityManager em, Utilisateur[] utilisateurs, Salle[] salles) {

        LocalDateTime now = LocalDateTime.now();

        for (int i = 0; i < 20; i++) {

            LocalDateTime debut = now.plusDays(random.nextInt(30));
            LocalDateTime fin = debut.plusHours(2);

            Reservation r = new Reservation(debut, fin, "Réunion");

            int statut = random.nextInt(10);

            if (statut < 8) {
                r.setStatut(StatutReservation.CONFIRMEE);
            } else if (statut < 9) {
                r.setStatut(StatutReservation.EN_ATTENTE);
            } else {
                r.setStatut(StatutReservation.ANNULEE);
            }

            Utilisateur u = utilisateurs[random.nextInt(utilisateurs.length)];
            Salle s = salles[random.nextInt(salles.length)];

            u.addReservation(r);
            s.addReservation(r);

            em.persist(r);
        }
    }

}