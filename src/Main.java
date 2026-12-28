import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        BookingManager manager = BookingManager.getInstance();

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n--- Frisörbokning ---");
                System.out.println("1. Boka en tid");
                System.out.println("2. Visa alla bokningar");
                System.out.println("3. Avboka en tid");
                System.out.println("0. Avsluta");
                System.out.print("Ditt val: ");

                try {
                    switch (scanner.nextLine().trim()) {
                        case "1" -> bokaTid(scanner, manager);
                        case "2" -> visaBokningar(manager);
                        case "3" -> avbokaTid(scanner, manager);
                        case "0" -> {
                            return;
                        }
                        default -> System.out.println("Välj 0, 1, 2 eller 3.");
                    }
                } catch (DateTimeParseException e) {
                    System.out.println("Ogiltigt datum. Använd formatet ÅÅÅÅ-MM-DD.");
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage());
                }
            }
        }
    }

    private static void bokaTid(Scanner scanner, BookingManager manager) {
        System.out.print("Kundens namn: ");
        String namn = scanner.nextLine().trim();
        if (namn.isBlank()) {
            System.out.println("Ange kundens namn.");
            return;
        }

        List<Hairdresser> frisorer = manager.getHairdressers();
        System.out.println("Välj frisör:");
        for (int i = 0; i < frisorer.size(); i++) {
            System.out.println((i + 1) + ". " + frisorer.get(i).getName());
        }
        Hairdresser frisor = frisorer.get(lasIndex(scanner, frisorer.size()));

        SalonTreatment[] behandlingar = SalonTreatment.values();
        System.out.println("Välj behandling:");
        for (int i = 0; i < behandlingar.length; i++) {
            SalonTreatment behandling = behandlingar[i];
            System.out.printf("%d. %s (%d kr, %d min)%n",
                    i + 1, behandling.getName(),
                    behandling.getPrice(), behandling.getDuration());
        }
        SalonTreatment behandling = behandlingar[lasIndex(scanner, behandlingar.length)];

        System.out.print("Datum (ÅÅÅÅ-MM-DD): ");
        LocalDate datum = LocalDate.parse(scanner.nextLine().trim());
        List<LocalTime> tider = manager.getAvailableTimes(frisor, datum);

        if (tider.isEmpty()) {
            System.out.println("Det finns inga lediga tider för frisören den dagen.");
            return;
        }

        System.out.println("Välj en ledig tid:");
        for (int i = 0; i < tider.size(); i++) {
            System.out.println((i + 1) + ". " + tider.get(i));
        }
        LocalTime tid = tider.get(lasIndex(scanner, tider.size()));

        Booking bokning = manager.createBooking(namn, frisor, behandling, datum, tid);
        System.out.println("Bokningen är klar: " + bokning);
    }

    private static void visaBokningar(BookingManager manager) {
        List<Booking> bokningar = manager.getBookings();
        if (bokningar.isEmpty()) {
            System.out.println("Det finns inga bokningar.");
            return;
        }

        for (Booking bokning : bokningar) {
            System.out.println(bokning);
        }
    }

    private static void avbokaTid(Scanner scanner, BookingManager manager) {
        if (manager.getBookings().isEmpty()) {
            System.out.println("Det finns inga bokningar att avboka.");
            return;
        }

        visaBokningar(manager);
        System.out.print("Ange bokningens ID (siffran efter #): ");
        int id = lasHeltal(scanner);

        if (manager.cancelBooking(id)) {
            System.out.println("Bokning #" + id + " är avbokad.");
        } else {
            System.out.println("Ingen bokning har ID " + id + ".");
        }
    }

    private static int lasIndex(Scanner scanner, int antal) {
        System.out.print("Ditt val: ");
        int val = lasHeltal(scanner);
        if (val < 1 || val > antal) {
            throw new IllegalArgumentException("Välj ett nummer mellan 1 och " + antal + ".");
        }
        return val - 1;
    }

    private static int lasHeltal(Scanner scanner) {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ange ett heltal.");
        }
    }
}