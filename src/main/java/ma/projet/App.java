package ma.projet;

import ma.projet.service.SalleService;
import ma.projet.service.ReservationService;
import ma.projet.test.TestScenarios;
import ma.projet.util.DataInitializer;
import ma.projet.util.DatabaseMigrationTool;
import ma.projet.util.PerformanceReport;

import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.util.Scanner;

public class App {

    public static void main(String[] args) {

        System.out.println("=== APPLICATION DE RÉSERVATION DE SALLES ===");

        EntityManagerFactory emf =
                Persistence.createEntityManagerFactory("gestion-reservations");

        try {

            SalleService salleService = new SalleService(emf);
            ReservationService reservationService = new ReservationService(emf);

            Scanner scanner = new Scanner(System.in);

            boolean exit = false;

            while (!exit) {

                System.out.println("\n===== MENU PRINCIPAL =====");
                System.out.println("1. Initialiser les données");
                System.out.println("2. Exécuter les scénarios de test");
                System.out.println("3. Exécuter la migration SQL");
                System.out.println("4. Générer le rapport de performance");
                System.out.println("5. Quitter");

                System.out.print("Votre choix : ");

                int choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {

                    case 1:

                        DataInitializer initializer =
                                new DataInitializer(emf);

                        initializer.initializeData();

                        break;

                    case 2:

                        TestScenarios tests =
                                new TestScenarios(emf, salleService, reservationService);

                        tests.runAllTests();

                        break;

                    case 3:

                        DatabaseMigrationTool migrationTool =
                                new DatabaseMigrationTool(
                                        "jdbc:mysql://localhost:3306/reservation_salles",
                                        "root",
                                        ""
                                );

                        migrationTool.executeMigration();

                        break;

                    case 4:

                        PerformanceReport report =
                                new PerformanceReport(emf);

                        report.runPerformanceTests();

                        break;

                    case 5:

                        exit = true;

                        System.out.println("Fermeture de l'application.");

                        break;

                    default:

                        System.out.println("Choix invalide.");
                }
            }

        } finally {

            emf.close();
        }
    }
}