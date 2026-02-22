import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Scanner;

public class CityRideLite {

    private ArrayList<Journey> journeyList;
    private int nextId;


    private BigDecimal adultTotal = BigDecimal.ZERO;
    private BigDecimal studentTotal = BigDecimal.ZERO;
    private BigDecimal childTotal = BigDecimal.ZERO;
    private BigDecimal seniorTotal = BigDecimal.ZERO;

    public CityRideLite() {
        journeyList = new ArrayList<>();
        nextId = 1;
    }

    public static void main(String[] args) {
        CityRideLite app = new CityRideLite();
        app.start();
    }

    private void start() {

        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {

            System.out.println("\n--- CityRide Lite ---");
            System.out.println("1. Add Journey");
            System.out.println("2. View Journeys");
            System.out.println("3. Remove Journey");
            System.out.println("4. Exit");
            System.out.print("Choose option: ");

            String choice = sc.nextLine();

            if (choice.equals("1")) {
                addJourney(sc);
            }
            else if (choice.equals("2")) {
                showJourneys();
            }
            else if (choice.equals("3")) {
                removeJourney(sc);
            }
            else if (choice.equals("4")) {
                running = false;
                System.out.println("Program ended.");
            }
            else {
                System.out.println("Invalid option.");
            }
        }

        sc.close();
    }

    private void addJourney(Scanner sc) {

        System.out.print("Enter date(DD/MM/YY: ");
        String date = sc.nextLine();

        int fromZone = getZone(sc, "From zone (1-5): ");
        int toZone = getZone(sc, "To zone (1-5): ");

        CityRideDataset.PassengerType type = getPassengerType(sc);
        CityRideDataset.TimeBand band = getTimeBand(sc);

        BigDecimal baseFare = CityRideDataset.getBaseFare(fromZone, toZone, band);
        BigDecimal discountedFare = FareCalculator.applyDiscount(baseFare, type);
        BigDecimal finalFare = applyCap(type, discountedFare);

        Journey j = new Journey(nextId, date, fromZone, toZone, type, band, finalFare);
        journeyList.add(j);
        nextId++;

        System.out.println("Journey added. Fare charged: £" + finalFare);
    }

    private void showJourneys() {

        if (journeyList.isEmpty()) {
            System.out.println("No journeys recorded.");
            return;
        }

        for (Journey j : journeyList) {
            System.out.println(j);
        }
    }

    private void removeJourney(Scanner sc) {

        System.out.print("Enter journey ID to remove: ");

        try {
            int id = Integer.parseInt(sc.nextLine());

            for (int i = 0; i < journeyList.size(); i++) {
                if (journeyList.get(i).getId() == id) {
                    journeyList.remove(i);
                    System.out.println("Journey removed.");
                    return;
                }
            }

            System.out.println("ID not found.");

        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
        }
    }

    private int getZone(Scanner sc, String message) {

        while (true) {
            try {
                System.out.print(message);
                int zone = Integer.parseInt(sc.nextLine());

                if (zone >= 1 && zone <= 5) {
                    return zone;
                }

                System.out.println("Zone must be between 1 and 5.");

            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number.");
            }
        }
    }

    private CityRideDataset.PassengerType getPassengerType(Scanner sc) {

        while (true) {
            System.out.print("Passenger type (ADULT/STUDENT/CHILD/SENIOR_CITIZEN): ");
            String input = sc.nextLine().toUpperCase();

            try {
                return CityRideDataset.PassengerType.valueOf(input);
            } catch (Exception e) {
                System.out.println("Invalid type.");
            }
        }
    }

    private CityRideDataset.TimeBand getTimeBand(Scanner sc) {

        while (true) {
            System.out.print("Time band (PEAK/OFF_PEAK): ");
            String input = sc.nextLine().toUpperCase();

            try {
                return CityRideDataset.TimeBand.valueOf(input);
            } catch (Exception e) {
                System.out.println("Invalid band.");
            }
        }
    }

    private BigDecimal applyCap(CityRideDataset.PassengerType type, BigDecimal fare) {

        BigDecimal cap = CityRideDataset.DAILY_CAP.get(type);
        BigDecimal total = getTotal(type);

        if (total.compareTo(cap) >= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal newTotal = total.add(fare);

        if (newTotal.compareTo(cap) > 0) {
            BigDecimal allowed = cap.subtract(total);
            setTotal(type, cap);
            return allowed.setScale(2, RoundingMode.HALF_UP);
        }

        setTotal(type, newTotal);
        return fare.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal getTotal(CityRideDataset.PassengerType type) {

        if (type == CityRideDataset.PassengerType.ADULT) return adultTotal;
        if (type == CityRideDataset.PassengerType.STUDENT) return studentTotal;
        if (type == CityRideDataset.PassengerType.CHILD) return childTotal;
        return seniorTotal;
    }

    private void setTotal(CityRideDataset.PassengerType type, BigDecimal value) {

        if (type == CityRideDataset.PassengerType.ADULT) adultTotal = value;
        else if (type == CityRideDataset.PassengerType.STUDENT) studentTotal = value;
        else if (type == CityRideDataset.PassengerType.CHILD) childTotal = value;
        else seniorTotal = value;
    }
}

class Journey {

    private int id;
    private String date;
    private int fromZone;
    private int toZone;
    private CityRideDataset.PassengerType type;
    private CityRideDataset.TimeBand band;
    private BigDecimal chargedFare;

    public Journey(int id, String date, int fromZone, int toZone,
                   CityRideDataset.PassengerType type,
                   CityRideDataset.TimeBand band,
                   BigDecimal chargedFare) {

        this.id = id;
        this.date = date;
        this.fromZone = fromZone;
        this.toZone = toZone;
        this.type = type;
        this.band = band;
        this.chargedFare = chargedFare;
    }

    public int getId() {
        return id;
    }

    public String toString() {
        return "ID: " + id +
                " | Date: " + date +
                " | From: " + fromZone +
                " -> To: " + toZone +
                " | Type: " + type +
                " | Fare: £" + chargedFare;
    }
}

class FareCalculator {

    public static BigDecimal applyDiscount(BigDecimal baseFare,
                                           CityRideDataset.PassengerType type) {

        BigDecimal rate = CityRideDataset.DISCOUNT_RATE.get(type);
        BigDecimal discount = baseFare.multiply(rate);

        return baseFare.subtract(discount)
                .setScale(2, RoundingMode.HALF_UP);
    }
}

final class CityRideDataset {

    public enum TimeBand { PEAK, OFF_PEAK }

    public enum PassengerType {
        ADULT, STUDENT, CHILD, SENIOR_CITIZEN
    }

    public static final java.util.Map<PassengerType, BigDecimal> DISCOUNT_RATE =
            java.util.Map.of(
                    PassengerType.ADULT, new BigDecimal("0.00"),
                    PassengerType.STUDENT, new BigDecimal("0.25"),
                    PassengerType.CHILD, new BigDecimal("0.50"),
                    PassengerType.SENIOR_CITIZEN, new BigDecimal("0.30")
            );

    public static final java.util.Map<PassengerType, BigDecimal> DAILY_CAP =
            java.util.Map.of(
                    PassengerType.ADULT, new BigDecimal("8.00"),
                    PassengerType.STUDENT, new BigDecimal("6.00"),
                    PassengerType.CHILD, new BigDecimal("4.00"),
                    PassengerType.SENIOR_CITIZEN, new BigDecimal("7.00")
            );

    public static BigDecimal getBaseFare(int fromZone, int toZone, TimeBand band) {

        int zones = Math.abs(toZone - fromZone) + 1;

        BigDecimal base = band == TimeBand.PEAK
                ? new BigDecimal("3.20")
                : new BigDecimal("2.70");

        return base.add(new BigDecimal(zones - 1)
                .multiply(new BigDecimal("0.80")));
    }
}