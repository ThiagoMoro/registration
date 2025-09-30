import java.util.*;
import java.util.stream.Collectors;

record Person(String firstName, String surname) {
    public Person {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("First name cannot be empty");
        }
        if (surname == null || surname.trim().isEmpty()) {
            throw new IllegalArgumentException("Surname cannot be empty");
        }
        firstName = capitaliseName(firstName.trim());
        surname = capitaliseName(surname.trim());
    }

    private static String capitaliseName(String name) {
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
    }

    public String fullName() {
        return firstName + " " + surname;
    }

    public String initials() {
        return firstName.charAt(0) + "." + surname.charAt(0) + ".";
    }
}

class PersonRegistry {
    private final List<Person> people = new ArrayList<>();

    public void addPerson(String firstName, String surname) {
        try {
            Person person = new Person(firstName, surname);
            people.add(person);
            System.out.println("Person registered: " + person.fullName());
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void listPeople() {
        if (people.isEmpty()) {
            System.out.println("No people registered.");
            return;
        }

        System.out.println("\nList of Registered People:");
        System.out.println("=".repeat(40));

        people.stream()
                .sorted((p1, p2) -> p1.surname().compareToIgnoreCase(p2.surname()))
                .forEach(person ->
                        System.out.printf("%s (%s)%n",
                                person.fullName(),
                                person.initials())
                );
    }

    public void searchByName(String searchTerm) {
        var results = people.stream()
                .filter(person ->
                        person.firstName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                                person.surname().toLowerCase().contains(searchTerm.toLowerCase())
                )
                .collect(Collectors.toList());

        if (results.isEmpty()) {
            System.out.println("No person found with: " + searchTerm);
        } else {
            System.out.println("\nSearch results for '" + searchTerm + "':");
            results.forEach(person ->
                    System.out.println(person.fullName())
            );
        }
    }

    public void showStatistics() {
        if (people.isEmpty()) {
            System.out.println("No data for statistics.");
            return;
        }

        System.out.println("\nStatistics:");
        System.out.println("Total people: " + people.size());

        var commonSurnames = people.stream()
                .collect(Collectors.groupingBy(Person::surname, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(3)
                .collect(Collectors.toList());

        System.out.println("Most common surnames:");
        commonSurnames.forEach(entry ->
                System.out.println("  " + entry.getKey() + ": " + entry.getValue() + " person(s)")
        );
    }

    public int getTotalPeople() {
        return people.size();
    }
}

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final PersonRegistry registry = new PersonRegistry();

    public static void main(String[] args) {
        System.out.println("Person Registration System - Java 17+");
        System.out.println("=".repeat(50));

        boolean continueRunning = true;

        while (continueRunning) {
            showMenu();
            int option = readOption();

            switch (option) {
                case 1 -> registerPerson();
                case 2 -> registry.listPeople();
                case 3 -> searchPerson();
                case 4 -> registry.showStatistics();
                case 5 -> {
                    System.out.println("Thank you for using the system!");
                    continueRunning = false;
                }
                default -> System.out.println("Invalid option! Please try again.");
            }

            if (continueRunning) {
                System.out.println("\nPress ENTER to continue...");
                scanner.nextLine();
            }
        }

        scanner.close();
    }

    private static void showMenu() {
        System.out.println("\n" + "=".repeat(40));
        System.out.println("MAIN MENU");
        System.out.println("=".repeat(40));
        System.out.println("1. Register person");
        System.out.println("2. List all people");
        System.out.println("3. Search person");
        System.out.println("4. View statistics");
        System.out.println("5. Exit");
        System.out.println("=".repeat(40));
        System.out.print("Choose an option (1-5): ");
    }

    private static int readOption() {
        try {
            int option = Integer.parseInt(scanner.nextLine().trim());
            return option;
        } catch (NumberFormatException e) {
            return -1; // Invalid option
        }
    }

    private static void registerPerson() {
        System.out.println("\nREGISTER NEW PERSON");
        System.out.println("-".repeat(30));

        System.out.print("Enter first name: ");
        String firstName = scanner.nextLine().trim();

        System.out.print("Enter surname: ");
        String surname = scanner.nextLine().trim();

        registry.addPerson(firstName, surname);

        System.out.println("\nTotal people registered: " + registry.getTotalPeople());
    }

    private static void searchPerson() {
        System.out.println("\nSEARCH PERSON");
        System.out.println("-".repeat(20));

        System.out.print("Enter search term (first name or surname): ");
        String term = scanner.nextLine().trim();

        if (!term.isEmpty()) {
            registry.searchByName(term);
        } else {
            System.out.println("Search term cannot be empty!");
        }
    }
}