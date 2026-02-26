    RentalSystem – Hibernate with MySQL and Console Application

A console-based rental system for a fictional members’ club.
Members can rent instruments, equipment and rehearsal rooms, 
all data is persisted in a MySQL database using Hibernate.
The focus of the project is persistence, ORM, and Hibernate 
– no UI frameworks or Spring.

    Technologies:

   1. Java 21 (runs it with Liberica 25, targeting 21)
   2. Maven for build and dependencies
   3. Hibernate ORM 
      Builds a single SessionFactory on startup (static initializer).
      This is used by all repositories to get Sessions.
      Shutdown is handled when the console app exits.
   4. MySQL (rentalsystem_db schema). Manual administration in MySQL Workbench.
   5. JUnit 5 + Mockito (service-layer tests, mocked repositories).
   6. Console UI (Scanner-based).

   Entry point:
   - public class Main 
   
    The ConsoleApp:
   
   Presents a looped menu:

   1. Show all members
   2. Show and filter rental objects (category + availability)
   3. Register new member (with choice of membership type)
   4. Search member (by name or email)
   5. Edit member
   6. Book rental
   7. Return rental (with possible early return, recalculating price)
   8. Show previous rentals for a member
   9. Show total income
   10. Exit

   Catches custom exceptions and prints user‑guiding messages.

    Running the Application:
   
   MySQL running locally with a database, rentalsystem_db.
   Schema created using SQL.

    From IntelliJ:

   Make sure project SDK is the same as your installed JDK (Liberica 25 with target 21).
   Run the Main class: se.baummann.util.Main. 
   
    Use the menu in the console.