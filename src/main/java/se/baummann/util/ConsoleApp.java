package se.baummann.util;

import se.baummann.entity.*;
import se.baummann.exception.*;
import se.baummann.repo.*;
import se.baummann.service.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

// ConsoleApp is used for testing and demonstration purposes,
// providing a simple command-line interface to interact with the rental system.
// It allows users to perform various operations such as viewing members,
// managing rentals, and view financial balance.
// Uses services to handle business logic, while repositories manage data access.
public class ConsoleApp {

    private final MemberService memberService;
    private final RentalService rentalService;
    private final RentalObjectService rentalObjectService;

    public ConsoleApp() {

        initializeDefaultData();

        this.memberService = new MemberService();
        this.rentalService = new RentalService();
        this.rentalObjectService = new RentalObjectService(
                new RentalObjectRepository(),
                new RentalRepository()

        );

    }

    public void run() {

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;

            while (running) {
                printMainMenu();
                String choice = scanner.nextLine();

                switch (choice) {
                    case "1" -> showAllMembers();
                    case "2" -> showRentalObjects(scanner);
                    case "3" -> registerNewMember(scanner);
                    case "4" -> searchMember(scanner);
                    case "5" -> updateMember(scanner);
                    case "6" -> bookRental(scanner);
                    case "7" -> returnRental(scanner);
                    case "8" -> showMemberRentals(scanner);
                    case "9" -> showTotalIncome();
                    case "10" -> {
                        running = false;
                        System.out.println("Avslutar...");

                    }
                    default -> System.out.println("Ogiltigt val, försök igen.");

                }
            }
        } finally {
            HibernateUtil.closeSessionFactory();

        }

    }

    // Helper methods for each menu option,
    // these interact with services and repositories to perform the necessary operations.

    private void printMainMenu() {
        System.out.println("\n--- RentalSystem ---");
        System.out.println("1. Se alla medlemmar");
        System.out.println("2. Se och filtrera hyresobjekt");
        System.out.println("3. Registrera ny medlem");
        System.out.println("4. Sök medlem");
        System.out.println("5. Ändra medlem");
        System.out.println("6. Boka hyresobjekt");
        System.out.println("7. Lämna tillbaka hyresobjekt");
        System.out.println("8. Se tidigare uthyrningar för en medlem");
        System.out.println("9. Se totala intäkter");
        System.out.println("10. Avsluta");
        System.out.print("Välj: ");
    }

    // Show all members in the system, displaying their id, name, and email. If no members are found, it informs the user.
    private void showAllMembers() {

        List<Member> members = memberService.getAllMembers();

        if (members.isEmpty()) {
            System.out.println("Inga medlemmar hittades.");

        } else {
            members.forEach(m -> System.out.println(
                    m.getMemberId() + ": " + m.getFirstName() + " " + m.getLastName() +
                            " - " + m.getEmail()

            ));

        }

    }

    // Filters and displays rental objects based on user input for category and availability.
    private void showRentalObjects(Scanner scanner) {
        System.out.print("Filtrera på kategori (instrument/utrustning/replokal, tom = alla): ");
        String type = scanner.nextLine().trim();
        System.out.print("Visa endast tillgängliga? (j/n): ");
        boolean availableOnly = scanner.nextLine().equalsIgnoreCase("j");

        List<RentalObject> objects = availableOnly
                ? rentalObjectService.getAvailableByType(type)
                : rentalObjectService.getByType(type);

        if (objects.isEmpty()) {
            System.out.println("Inga hyresobjekt hittades för vald filterkombination.");
            return;
        }

        objects.forEach(o -> System.out.println(
                o.getId() + ": " + o.getName() +
                        " (" + o.getObjectCategory() + ") - " + o.getPricePerDay() + " kr/dag"
        ));
    }

    // Registers a new member by collecting their first name, last name, email, and membership type.
    // It validates the input and creates a new member using the MemberService, displaying the new
    // member's id upon successful creation.
    // If no membership types are defined, it prompts the user to contact the administrator.
    private void registerNewMember(Scanner scanner) {
        System.out.print("Förnamn: ");
        String firstName = scanner.nextLine();
        System.out.print("Efternamn: ");
        String lastName = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();

        MembershipTypeRepository membershipTypeRepo = new MembershipTypeRepository();
        List<MembershipType> types = membershipTypeRepo.findAll();
        if (types.isEmpty()) {
            System.out.println("Inga medlemsnivåer finns definierade. Kontakta administratör.");
            return;
        }

        System.out.println("Välj medlemskapstyp:");
        for (int i = 0; i < types.size(); i++) {
            MembershipType t = types.get(i);
            System.out.println((i + 1) + ". " + t.getType() +
                    " (" + t.getDiscountPercent() + "% rabatt)");
        }
        System.out.print("Val (1-" + types.size() + "): ");
        String choiceStr = scanner.nextLine();
        int choice;
        try {
            choice = Integer.parseInt(choiceStr);
        } catch (NumberFormatException e) {
            System.out.println("Ogiltigt val.");
            return;
        }
        if (choice < 1 || choice > types.size()) {
            System.out.println("Ogiltigt val.");
            return;
        }

        MembershipType selectedType = types.get(choice - 1);

        Member member = memberService.createMember(firstName, lastName, email, selectedType);
        System.out.println("Medlem skapad med id: " + member.getMemberId());
    }

    // Searches for members based on a user-provided search term, which can match either the member's name or email.
    private void searchMember(Scanner scanner) {
        System.out.print("Sökmedlem på namn eller email: ");
        String search = scanner.nextLine().trim();
        List<Member> results = memberService.searchMembers(search);
        if (results.isEmpty()) {
            System.out.println("Ingen medlem hittades.");
        } else {
            results.forEach(m -> System.out.println(
                    m.getMemberId() + ": " + m.getFirstName() + " " + m.getLastName() +
                            " - " + m.getEmail()
            ));
        }
    }

    // Updates an existing member's information by prompting the user for the member's id and new details.
    // It allows the user to leave fields blank to keep existing values. If the member is not found, it informs the user accordingly.
    private void updateMember(Scanner scanner) {
        System.out.print("Medlems-id att ändra: ");
        int memberId = Integer.parseInt(scanner.nextLine());
        Member member = memberService.getMemberById(memberId);
        if (member == null) {
            System.out.println("Medlem hittades inte.");
            return;
        }

        System.out.print("Nytt förnamn (" + member.getFirstName() + "): ");
        String firstName = scanner.nextLine();
        System.out.print("Nytt efternamn (" + member.getLastName() + "): ");
        String lastName = scanner.nextLine();
        System.out.print("Ny email (" + member.getEmail() + "): ");
        String email = scanner.nextLine();

        memberService.updateMember(memberId,
                firstName.isBlank() ? member.getFirstName() : firstName,
                lastName.isBlank() ? member.getLastName() : lastName,
                email.isBlank() ? member.getEmail() : email
        );
        System.out.println("Medlem uppdaterad!");
    }

    // Books a rental by collecting the member id, rental object id, and rental period from the user.
    // It validates the input and attempts to create a new rental using the RentalService,
    // handling various exceptions that may occur during the booking process,
    // such as missing member, unavailable rental object, invalid rental dates,
    // or existing rental conflicts. Upon successful booking,
    // it displays the rental id and total price.
    private void bookRental(Scanner scanner) {
        System.out.print("Medlems-id: ");
        int memberId = Integer.parseInt(scanner.nextLine());
        System.out.print("Objekt-id: ");
        int objectId = Integer.parseInt(scanner.nextLine());
        System.out.print("Startdatum (yyyy-mm-dd): ");
        LocalDate start = LocalDate.parse(scanner.nextLine());
        System.out.print("Slutdatum (yyyy-mm-dd): ");
        LocalDate end = LocalDate.parse(scanner.nextLine());

        try {
            Rental rental = rentalService.bookRental(
                    memberService.getMemberById(memberId),
                    rentalObjectService.getById(objectId),
                    start, end, null
            );

            System.out.println("Uthyrning bokad med id: " + rental.getId() +
                    ". Totalpris: " + rental.getTotalPrice() + " kr");

        } catch (MissingMemberException e) {
            System.out.println("Kunde inte boka: medlemmen hittades inte.");

        } catch (RentalObjectNotFoundException e) {
            System.out.println("Kunde inte boka: hyresobjektet hittades inte.");

        } catch (InvalidRentalDatesException e) {
            System.out.println("Kunde inte boka: " + e.getMessage());

        } catch (RentalAlreadyExistsException e) {
            System.out.println("Kunde inte boka: " + e.getMessage());

        }
    }

    // Returns a rental by asking the user for the rental id and an optional return date.
    // It updates the rental's return date and total price accordingly, allowing for early returns if specified.
    // If the rental is not found, it informs the user.
    private void returnRental(Scanner scanner) {
        System.out.print("Ange uthyrnings-id: ");
        int rentalId = Integer.parseInt(scanner.nextLine());
        Rental rental = rentalService.getRentalById(rentalId);
        if (rental == null) {
            System.out.println("Uthyrning hittades inte.");
            return;
        }

        System.out.print("Avsluta hyresperioden tidigare? (yyyy-mm-dd, tom = idag): ");
        String returnInput = scanner.nextLine();
        LocalDate returnedAt = returnInput.isBlank() ? LocalDate.now() : LocalDate.parse(returnInput);

        rentalService.returnRental(rental, returnedAt);
        System.out.println("Uthyrning uppdaterad. Nytt totalpris: " + rental.getTotalPrice() + " kr");

    }

    private void showMemberRentals(Scanner scanner) {
        System.out.print("Ange medlems-id: ");
        int memberId = Integer.parseInt(scanner.nextLine());
        List<Rental> rentals = rentalService.getRentalsByMember(memberId);

        if (rentals.isEmpty()) {
            System.out.println("Ingen uthyrning hittades för medlem " + memberId);
        } else {
            rentals.forEach(r ->
                    System.out.println(r.getId() + ": Objekt ID " + r.getRentalObject() +
                            " (" + r.getStartDate() + " -> " + r.getEndDate() + ")" +
                            (r.getReturnedAt() == null ? " [Aktiv]" : " [Återlämnad " + r.getReturnedAt() + "]"))
            );
        }
    }

    // Calculates and displays the total income from member fees and rentals, providing a financial overview of the system's earnings.
    private void showTotalIncome() {
        BigDecimal totalMemberFees = memberService.getTotalMemberFees();
        BigDecimal totalRentalIncome = rentalService.getTotalRentalIncome();
        System.out.println("Totala medlemsavgifter: " + totalMemberFees + " kr");
        System.out.println("Totala intäkter från uthyrningar: " + totalRentalIncome + " kr");

    }

    private void initializeDefaultData() {
        MembershipTypeRepository membershipTypeRepo = new MembershipTypeRepository();

        if (membershipTypeRepo.findAll().isEmpty()) {
            membershipTypeRepo.save(new MembershipType("Standard", BigDecimal.ZERO));
            membershipTypeRepo.save(new MembershipType("Student", BigDecimal.valueOf(10)));
            membershipTypeRepo.save(new MembershipType("Premium", BigDecimal.valueOf(20)));
            System.out.println("Default membership types created");

        }

    }

}

