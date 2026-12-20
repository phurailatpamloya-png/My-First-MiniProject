import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Bus Ticket Booking System (Transportation)
 * Compile: javac data.java
 * Run: java data
 */
public class data {
    private static final Scanner SCANNER = new Scanner(System.in);

    private static final String ADMIN_EMAIL = "phurailatpamloya@gmail.com"; // Configured Admin email
    private static final String ADMIN_PASS = "loya9863374953"; // Configured Admin password

    public static void main(String[] args) { // Program entry point where execution starts
        BusBookingService service = new BusBookingService();
        service.seedSampleBuses(); // Loads the 12 default bus routes into the system

        System.out.println("===================================================="); // Prints top banner line
        System.out.println("        BUS TICKET BOOKING SYSTEM");
        System.out.println("====================================================");

        boolean appRunning = true;
        while (appRunning) {
            printPortalMenu(); // Displays separate User vs Admin access choices
            int portalChoice = readInt("Select portal (0-2): "); // Reads validated portal choice

            switch (portalChoice) {
                case 1:
                    runUserPortal(service); // Opens the Passenger booking interface
                    break;
                case 2:
                    if (authenticateAdmin()) { // Verifies Admin username and password before granting access
                        runAdminPortal(service); // Opens the Admin route-management interface
                    }
                    break;
                case 0:
                    appRunning = false;
                    System.out.println("Thank you for using the Bus Ticket Booking System. Safe travels!");
                    break;
                default:
                    System.out.println("Invalid option. Please choose 0, 1, or 2.");
            }
        }
        SCANNER.close(); // Closes the input scanner before the program exits
    }

    private static void printPortalMenu() { // Prints the top-level role access menu
        System.out.println("\n=================== ACCESS PORTAL ==================");
        System.out.println("1. User (Passenger) Interface");
        System.out.println("2. Admin Access (Add / Delete Routes)");
        System.out.println("0. Exit");
        System.out.println("====================================================");
    }

    private static boolean authenticateAdmin() { // Validates Admin password for the configured admin account
        System.out.println("\n--- Admin Login (" + ADMIN_EMAIL + ") ---");
        String password = readNonEmptyLine("Enter Admin Password: "); // Reads admin password
        if (ADMIN_PASS.equals(password)) { // Checks exact password match
            System.out.println("Admin access granted.");
            return true;
        }
        System.out.println("Incorrect admin password.");
        return false;
    }

    private static void runUserPortal(BusBookingService service) { // Runs the Passenger-only menu loop
        boolean loggedIn = true;
        while (loggedIn) {
            printUserMenu(); // Displays passenger booking options
            int choice = readInt("Enter your choice: "); // Reads validated menu number

            switch (choice) {
                case 1:
                    service.displayAllBuses(); // Prints a table of all buses and seat counts
                    break;
                case 2:
                    handleSearchBuses(service); // Asks for source/destination and searches matching buses
                    break;
                case 3:
                    handleViewSeatMap(service); // Shows the visual seat layout for a chosen bus
                    break;
                case 4:
                    handleBookTicket(service); // Runs the full seat booking and payment flow
                    break;
                case 5:
                    handleViewTicket(service); // Looks up and prints a ticket receipt by PNR
                    break;
                case 6:
                    handleCancelTicket(service); // Cancels a ticket by PNR and frees its seats
                    break;
                case 7:
                    service.displayAllBookings(); // Prints a summary of bookings made
                    break;
                case 0:
                    loggedIn = false;
                    System.out.println("Logged out of User Interface.");
                    break;
                default:
                    System.out.println("Invalid option. Please choose between 0 and 7.");
            }
        }
    }

    private static void runAdminPortal(BusBookingService service) { // Runs the Admin-only route management loop
        boolean loggedIn = true;
        while (loggedIn) {
            printAdminMenu(); // Displays admin route management options
            int choice = readInt("Enter admin choice: "); // Reads validated admin menu number

            switch (choice) {
                case 1:
                    service.displayAllBuses(); // Shows all currently scheduled bus routes
                    break;
                case 2:
                    handleAddBus(service); // Lets admin add a new bus route
                    break;
                case 3:
                    handleDeleteBus(service); // Lets admin delete an existing bus route
                    break;
                case 4:
                    handleVerifyBookings(service); // Lets admin confirm or decline pending ticket requests
                    break;
                case 5:
                    service.displayAllBookings(); // Lets admin inspect all passenger bookings
                    break;
                case 0:
                    loggedIn = false;
                    System.out.println("Logged out of Admin Access.");
                    break;
                default:
                    System.out.println("Invalid option. Please choose between 0 and 5.");
            }
        }
    }

    private static void printUserMenu() { // Prints the Passenger interface menu options
        System.out.println("\n----------------- USER MENU ------------------------");
        System.out.println("1. View All Buses");
        System.out.println("2. Search Buses by Route");
        System.out.println("3. View Seat Availability Map");
        System.out.println("4. Book Bus Ticket");
        System.out.println("5. View Ticket by PNR");
        System.out.println("6. Cancel Ticket");
        System.out.println("7. View Bookings");
        System.out.println("0. Logout to Portal");
        System.out.println("----------------------------------------------------");
    }

    private static void printAdminMenu() { // Prints the Admin interface menu options
        System.out.println("\n----------------- ADMIN MENU -----------------------");
        System.out.println("1. View All Bus Routes");
        System.out.println("2. Add New Bus Route");
        System.out.println("3. Delete Bus Route");
        System.out.println("4. Verify Pending Bookings (Confirm / Decline)");
        System.out.println("5. View All Bookings");
        System.out.println("0. Logout to Portal");
        System.out.println("----------------------------------------------------");
    }

    private static void handleSearchBuses(BusBookingService service) { // Collects cities and searches buses
        String source = readNonEmptyLine("Enter Source City: "); // Reads non-empty starting city name
        String destination = readNonEmptyLine("Enter Destination City: "); // Reads non-empty destination city name
        service.searchBuses(source, destination); // Finds and prints buses matching both cities
    }

    private static void handleViewSeatMap(BusBookingService service) { // Shows seats for a chosen bus
        service.displayAllBuses(); // Lists all buses so user can pick a Bus ID
        String busId = readNonEmptyLine("Enter Bus ID to view seat map (e.g., BUS101): "); // Reads Bus ID input
        Bus bus = service.findBusById(busId); // Looks up the Bus object by its ID
        if (bus == null) {
            System.out.println("No bus found with ID: " + busId);
            return;
        }
        bus.printSeatLayout(); // Displays available [01] and booked [XX] seats
    }

    private static void handleBookTicket(BusBookingService service) { // Handles seat selection, passengers, and payment
        service.displayAllBuses(); // Displays all buses to choose from
        String busId = readNonEmptyLine("Enter Bus ID to book: "); // Reads chosen Bus ID
        Bus bus = service.findBusById(busId); // Fetches matching Bus object
        if (bus == null) {
            System.out.println("No bus found with ID: " + busId);
            return;
        }
        if (bus.getAvailableSeatCount() == 0) { // Checks if any seats remain on the bus
            System.out.println("Sorry, this bus is fully booked.");
            return;
        }

        bus.printSeatLayout(); // Prints seat map before user selects seat numbers
        int seatCount = readIntInRange("How many seats do you want to book? ", 1, bus.getAvailableSeatCount()); // Ensures
                                                                                                                // count
                                                                                                                // is
                                                                                                                // within
                                                                                                                // available
                                                                                                                // seats

        List<Integer> selectedSeats = new ArrayList<>();
        for (int i = 1; i <= seatCount; i++) {
            while (true) {
                int seatNo = readIntInRange("Enter seat number " + i + " (1-" + bus.getTotalSeats() + "): ", // Reads
                                                                                                             // valid
                                                                                                             // seat
                                                                                                             // number
                                                                                                             // within
                                                                                                             // bus
                                                                                                             // capacity
                        1, bus.getTotalSeats()); // Gets total seats in this bus
                if (bus.isSeatBooked(seatNo)) { // Checks whether seat is already taken
                    System.out.println("Seat " + seatNo + " is already booked. Choose another seat.");
                } else if (selectedSeats.contains(seatNo)) { // Prevents selecting the same seat twice
                    System.out.println("You already selected seat " + seatNo + ". Choose a different seat.");
                } else {
                    selectedSeats.add(seatNo); // Adds seat number to the chosen seat list
                    break;
                }
            }
        }

        LocalDate travelDate = readTravelDate("Enter Date of Travel (YYYY-MM-DD, e.g., " + LocalDate.now() + "): "); // Reads
                                                                                                                     // valid
                                                                                                                     // future/today
                                                                                                                     // travel
                                                                                                                     // date
        String phone = readNonEmptyLine("Enter Booking Contact Phone Number: "); // Reads shared contact phone number

        List<Passenger> passengers = new ArrayList<>();
        for (int i = 0; i < selectedSeats.size(); i++) { // Loops once for every selected seat
            int seatNo = selectedSeats.get(i); // Gets the seat number at index i
            System.out.println("\n--- Passenger " + (i + 1) + " (Seat " + seatNo + ") ---");
            String passengerName = readNonEmptyLine("Enter Passenger Full Name: "); // Reads this passenger's full name
            int age = readIntInRange("Enter Passenger Age: ", 1, 120); // Reads age between 1 and 120
            String aadhaarNumber = readAadhaarNumber("Enter 12-Digit Aadhaar Number: "); // Reads and formats 12-digit
                                                                                         // Aadhaar
            passengers.add(new Passenger(seatNo, passengerName, age, aadhaarNumber)); // Stores passenger details in the
                                                                                      // list
        }

        double totalFare = bus.getFarePerSeat() * selectedSeats.size(); // Calculates total fare from seat fare x seat
                                                                        // count
        String[] paymentInfo = selectPaymentOption(totalFare); // Lets user pick payment method and creates txn info

        Booking booking = service.createBooking(bus, travelDate, phone, passengers, // Creates pending booking, holds seats, generates PNR
                selectedSeats, paymentInfo[0], paymentInfo[1], paymentInfo[2]);
        System.out.println("\nBooking Submitted! Awaiting Admin Verification (Confirm / Decline).");
        booking.printReceipt(); // Prints the formatted bus ticket receipt with PENDING status
    }

    private static void handleViewTicket(BusBookingService service) { // Prompts for PNR and shows ticket receipt
        String pnr = readNonEmptyLine("Enter Booking PNR (e.g., PNR1001): "); // Reads PNR number from user
        Booking booking = service.findBookingByPnr(pnr); // Looks up booking by PNR
        if (booking == null) {
            System.out.println("No booking found with PNR: " + pnr);
            return;
        }
        booking.printReceipt(); // Prints full ticket details
    }

    private static void handleCancelTicket(BusBookingService service) { // Prompts for PNR and cancels that booking
        String pnr = readNonEmptyLine("Enter Booking PNR to cancel: "); // Reads PNR to cancel
        service.cancelBooking(pnr); // Releases seats and marks booking cancelled
    }

    private static void handleAddBus(BusBookingService service) { // Admin flow to register a new bus route
        String busId = readNonEmptyLine("Enter New Bus ID (e.g., BUS105): ").toUpperCase(); // Reads Bus ID and converts
                                                                                            // to uppercase
        if (service.findBusById(busId) != null) { // Checks if Bus ID is already in use
            System.out.println("A bus with ID " + busId + " already exists.");
            return;
        }
        String busName = readNonEmptyLine("Enter Bus Operator / Name: "); // Reads bus operator name
        String busType = readNonEmptyLine("Enter Bus Type (e.g., AC Sleeper, Non-AC Seater): "); // Reads coach type
        String source = readNonEmptyLine("Enter Source City: "); // Reads starting city
        String destination = readNonEmptyLine("Enter Destination City: "); // Reads destination city
        String departureTime = readNonEmptyLine("Enter Departure Time (e.g., 21:30): "); // Reads departure time
        int totalSeats = readIntInRange("Enter Total Seats (8-60): ", 8, 60); // Reads valid seat capacity
        double fare = readPositiveDouble("Enter Fare per Seat: "); // Reads positive ticket price

        Bus newBus = new Bus(busId, busName, busType, source, destination, departureTime, totalSeats, fare);
        service.addBus(newBus); // Saves the new bus into the service map
        System.out.println("New bus route added successfully: " + busId);
    }

    private static void handleDeleteBus(BusBookingService service) { // Admin flow to delete an existing bus route
        service.displayAllBuses(); // Displays all buses so admin can pick a Bus ID
        String busId = readNonEmptyLine("Enter Bus ID to delete (e.g., BUS105): "); // Reads Bus ID to remove
        service.deleteBus(busId); // Deletes the bus route from the fleet
    }

    private static void handleVerifyBookings(BusBookingService service) { // Admin flow to confirm or decline pending bookings
        if (!service.displayPendingBookings()) { // Shows pending bookings and returns false if none exist
            return;
        }
        String pnr = readNonEmptyLine("Enter Pending PNR to verify (e.g., PNR1001): "); // Reads PNR to review
        Booking booking = service.findBookingByPnr(pnr); // Looks up the booking by PNR
        if (booking == null) {
            System.out.println("No booking found with PNR: " + pnr);
            return;
        }
        if (!"PENDING".equals(booking.getStatus())) { // Ensures only pending bookings can be verified
            System.out.println("Booking " + booking.getPnr() + " is already " + booking.getStatus() + ".");
            return;
        }
        booking.printReceipt(); // Displays full passenger & payment details for verification
        System.out.println("1. Confirm Ticket");
        System.out.println("2. Decline Ticket (Releases Seats)");
        int decision = readIntInRange("Choose verification action (1-2): ", 1, 2); // Reads admin confirm/decline choice
        service.verifyBooking(pnr, decision == 1); // Confirms (true) or declines (false) the booking
    }

    private static String readNonEmptyLine(String prompt) { // Helper method: keeps asking until non-blank text is
                                                            // entered
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim(); // Reads line and removes leading/trailing spaces
            if (!input.isEmpty()) { // Ensures input is not empty
                return input;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    private static int readInt(String prompt) { // Helper method: keeps asking until a valid integer is entered
        while (true) {
            System.out.print(prompt);
            String line = SCANNER.nextLine().trim(); // Reads text input and trims spaces
            try {
                return Integer.parseInt(line); // Converts text into an int value
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static int readIntInRange(String prompt, int min, int max) { // Helper method: reads an integer within [min,
                                                                         // max]
        while (true) {
            int value = readInt(prompt); // Reuses readInt() to get a whole number
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Please enter a number between " + min + " and " + max + ".");
        }
    }

    private static double readPositiveDouble(String prompt) { // Helper method: reads a decimal number greater than 0
        while (true) {
            System.out.print(prompt);
            String line = SCANNER.nextLine().trim(); // Reads input text and trims whitespace
            try {
                double value = Double.parseDouble(line); // Parses string into a double
                if (value > 0) {
                    return value;
                }
                System.out.println("Value must be greater than zero.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static LocalDate readTravelDate(String prompt) { // Helper method: parses YYYY-MM-DD and rejects past dates
        while (true) {
            String input = readNonEmptyLine(prompt); // Reads non-empty date string
            try {
                LocalDate date = LocalDate.parse(input); // Parses string into a LocalDate object
                if (date.isBefore(LocalDate.now())) { // Compares entered date against today's date
                    System.out.println("Travel date cannot be in the past.");
                    continue;
                }
                return date;
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please use YYYY-MM-DD.");
            }
        }
    }

    private static String readAadhaarNumber(String prompt) { // Helper method: validates 12 digits and formats XXXX XXXX
                                                             // XXXX
        while (true) {
            String raw = readNonEmptyLine(prompt).replaceAll("\\s+", ""); // Removes all spaces before checking digits
            if (raw.matches("\\d{12}")) { // Checks that input is exactly 12 numeric digits
                return raw.substring(0, 4) + " " + raw.substring(4, 8) + " " + raw.substring(8, 12); // Splits into
                                                                                                     // 4-digit groups
            }
            System.out.println("Invalid Aadhaar number. Please enter exactly 12 digits.");
        }
    }

    private static String[] selectPaymentOption(double totalFare) { // Handles payment choice and returns [method,
                                                                    // status, txnId]
        System.out.printf("%nTotal Fare Payable: Rs. %.2f%n", totalFare); // Displays formatted fare amount
        System.out.println("Select Payment Option:");
        System.out.println("1. UPI");
        System.out.println("2. Credit / Debit Card");
        System.out.println("3. Net Banking");
        System.out.println("4. Pay at Boarding (Cash)");

        int option = readIntInRange("Choose payment method (1-4): ", 1, 4); // Reads payment choice between 1 and 4
        String txnId = "TXN" + (System.currentTimeMillis() % 100000000L); // Generates an 8-digit transaction ID from
                                                                          // current time

        switch (option) {
            case 1:
                String upiId = readNonEmptyLine("Enter UPI ID (e.g., name@upi): "); // Reads user's UPI ID
                return new String[] { "UPI (" + upiId + ")", "PAID", txnId };
            case 2:
                String cardDigits;
                while (true) {
                    cardDigits = readNonEmptyLine("Enter 16-Digit Card Number: ").replaceAll("\\s+", ""); // Reads card
                                                                                                          // digits
                                                                                                          // without
                                                                                                          // spaces
                    if (cardDigits.matches("\\d{16}")) { // Verifies card number has 16 digits
                        break;
                    }
                    System.out.println("Invalid card number. Please enter 16 digits.");
                }
                return new String[] { "Card (XXXX " + cardDigits.substring(12) + ")", "PAID", txnId }; // Masks first 12
                                                                                                       // digits, keeps
                                                                                                       // last 4
            case 3:
                String bank = readNonEmptyLine("Enter Bank Name (e.g., SBI, HDFC, ICICI): "); // Reads bank name for net
                                                                                              // banking
                return new String[] { "Net Banking (" + bank + ")", "PAID", txnId };
            default:
                return new String[] { "Pay at Boarding (Cash)", "PAY AT BOARDING", "DUE-AT-BOARDING" };
        }
    }
}

class Bus {
    private final String busId;
    private final String busName;
    private final String busType;
    private final String source;
    private final String destination;
    private final String departureTime;
    private final int totalSeats;
    private final double farePerSeat;
    private final boolean[] seatsBooked; // 1-indexed: seatsBooked[1..totalSeats]

    public Bus(String busId, String busName, String busType, String source, String destination,
            String departureTime, int totalSeats, double farePerSeat) { // Constructor: initializes a new Bus object
        this.busId = busId.toUpperCase(); // Normalizes Bus ID to uppercase
        this.busName = busName;
        this.busType = busType;
        this.source = source;
        this.destination = destination;
        this.departureTime = departureTime;
        this.totalSeats = totalSeats;
        this.farePerSeat = farePerSeat;
        this.seatsBooked = new boolean[totalSeats + 1];
    }

    public String getBusId() { // Returns the Bus ID
        return busId;
    }

    public String getBusName() { // Returns the bus operator name
        return busName;
    }

    public String getBusType() { // Returns the coach type (e.g., AC Sleeper)
        return busType;
    }

    public String getSource() { // Returns the starting city
        return source;
    }

    public String getDestination() { // Returns the destination city
        return destination;
    }

    public String getDepartureTime() { // Returns the departure time
        return departureTime;
    }

    public int getTotalSeats() { // Returns total seat capacity of this bus
        return totalSeats;
    }

    public double getFarePerSeat() { // Returns ticket price per seat
        return farePerSeat;
    }

    public boolean isSeatBooked(int seatNumber) { // Checks if seat is out of range or already booked
        return seatNumber < 1 || seatNumber > totalSeats || seatsBooked[seatNumber];
    }

    public int getAvailableSeatCount() { // Counts how many seats are currently unbooked
        int available = 0;
        for (int i = 1; i <= totalSeats; i++) {
            if (!seatsBooked[i]) {
                available++;
            }
        }
        return available;
    }

    public void bookSeats(List<Integer> seatNumbers) { // Marks each seat in the list as booked (true)
        for (int seat : seatNumbers) {
            if (seat >= 1 && seat <= totalSeats) {
                seatsBooked[seat] = true;
            }
        }
    }

    public void releaseSeats(List<Integer> seatNumbers) { // Marks cancelled seats as available again (false)
        for (int seat : seatNumbers) {
            if (seat >= 1 && seat <= totalSeats) {
                seatsBooked[seat] = false;
            }
        }
    }

    public void printSummaryRow() { // Prints one formatted table row describing this bus
        System.out.printf("%-8s | %-18s | %-13s | %-12s -> %-12s | %-5s | %2d/%-2d | Rs. %.2f%n", // Formats bus details
                                                                                                  // into aligned
                                                                                                  // columns
                busId, busName, busType, source, destination, departureTime,
                getAvailableSeatCount(), totalSeats, farePerSeat); // Inserts available seat count
    }

    public void printSeatLayout() { // Prints the 2+2 visual seat map for this bus
        System.out.println("\nSeat Layout for " + busId + " (" + busName + " - " + busType + ")");
        System.out.println("Route: " + source + " -> " + destination + " | Departure: " + departureTime);
        System.out.println("Legend: [01] = Available, [XX] = Booked");
        System.out.println("----------------------------------------");
        for (int i = 1; i <= totalSeats; i++) {
            String label = seatsBooked[i] ? "[XX]" : String.format("[%02d]", i); // Formats seat number as two digits
                                                                                 // like [01]
            System.out.print(label + " ");
            if (i % 4 == 2) {
                System.out.print("   "); // Adds aisle gap after every 2 seats
            }
            if (i % 4 == 0) {
                System.out.println(); // Moves to next row after 4 seats
            }
        }
        if (totalSeats % 4 != 0) {
            System.out.println();
        }
        System.out.println("----------------------------------------");
        System.out.println("Available Seats: " + getAvailableSeatCount() + " / " + totalSeats); // Shows remaining seat
                                                                                                // count
    }
}

class Passenger {
    private final int seatNumber;
    private final String name;
    private final int age;
    private final String aadhaarNumber;

    public Passenger(int seatNumber, String name, int age, String aadhaarNumber) { // Constructor: stores one
                                                                                   // passenger's seat and ID info
        this.seatNumber = seatNumber;
        this.name = name;
        this.age = age;
        this.aadhaarNumber = aadhaarNumber;
    }

    public int getSeatNumber() { // Returns seat number assigned to this passenger
        return seatNumber;
    }

    public String getName() { // Returns passenger full name
        return name;
    }

    public int getAge() { // Returns passenger age
        return age;
    }

    public String getAadhaarNumber() { // Returns formatted 12-digit Aadhaar number
        return aadhaarNumber;
    }
}

class Booking {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"); // Formatter
                                                                                                           // for
                                                                                                           // booking
                                                                                                           // timestamp
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy"); // Formatter for
                                                                                                       // travel date

    private final String pnr;
    private final Bus bus;
    private final LocalDate travelDate;
    private final String contactNumber;
    private final List<Passenger> passengers;
    private final List<Integer> seatNumbers;
    private final double totalFare;
    private final String paymentMethod;
    private final String paymentStatus;
    private final String transactionId;
    private final LocalDateTime bookedAt;
    private String status;

    public Booking(String pnr, Bus bus, LocalDate travelDate, String contactNumber,
            List<Passenger> passengers, List<Integer> seatNumbers, double totalFare,
            String paymentMethod, String paymentStatus, String transactionId) { // Constructor: creates a confirmed
                                                                                // booking record
        this.pnr = pnr;
        this.bus = bus;
        this.travelDate = travelDate;
        this.contactNumber = contactNumber;
        this.passengers = new ArrayList<>(passengers);
        this.seatNumbers = new ArrayList<>(seatNumbers);
        this.totalFare = totalFare;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.transactionId = transactionId;
        this.bookedAt = LocalDateTime.now(); // Captures current date and time of booking
        this.status = "PENDING"; // Starts as PENDING until Admin confirms or declines
    }

    public String getPnr() { // Returns unique booking PNR code
        return pnr;
    }

    public Bus getBus() { // Returns Bus object for this booking
        return bus;
    }

    public List<Integer> getSeatNumbers() { // Returns list of booked seat numbers
        return seatNumbers;
    }

    public double getTotalFare() { // Returns total fare paid or due
        return totalFare;
    }

    public String getStatus() { // Returns booking status (CONFIRMED or CANCELLED)
        return status;
    }

    public void markConfirmed() { // Changes booking status to CONFIRMED after admin approval
        this.status = "CONFIRMED";
    }

    public void markDeclined() { // Changes booking status to DECLINED after admin rejection
        this.status = "DECLINED";
    }

    public void markCancelled() { // Changes booking status to CANCELLED
        this.status = "CANCELLED";
    }

    public void printReceipt() { // Prints the full ticket receipt with all passengers and payment info
        System.out.println("==================== BUS TICKET ====================");
        System.out.println("PNR Number    : " + pnr);
        System.out.println("Status        : " + status);
        System.out.println("Booked At     : " + bookedAt.format(FORMATTER)); // Formats booking timestamp as dd-MM-yyyy
                                                                             // HH:mm:ss
        System.out.println("Travel Date   : " + travelDate.format(DATE_FORMATTER)); // Formats travel date as dd-MM-yyyy
        System.out.println("----------------------------------------------------");
        System.out.println("Passengers    : " + passengers.size()); // Prints total number of passengers
        for (Passenger p : passengers) {
            System.out.printf("  Seat %-2d     : %s (Age: %d) | Aadhaar: %s%n", // Prints each passenger's seat, name,
                                                                                // age, and Aadhaar
                    p.getSeatNumber(), p.getName(), p.getAge(), p.getAadhaarNumber()); // Reads fields from Passenger
                                                                                       // object
        }
        System.out.println("Phone         : " + contactNumber);
        System.out.println(
                "Bus           : " + bus.getBusId() + " - " + bus.getBusName() + " (" + bus.getBusType() + ")"); // Gets
                                                                                                                 // bus
                                                                                                                 // details
                                                                                                                 // via
                                                                                                                 // getters
        System.out.println("Route         : " + bus.getSource() + " -> " + bus.getDestination()); // Gets source and
                                                                                                  // destination cities
        System.out.println("Departure     : " + bus.getDepartureTime()); // Gets bus departure time
        System.out.println("Seat(s)       : " + seatNumbers);
        System.out.println("Payment       : " + paymentMethod + " (" + paymentStatus + ")");
        System.out.println("Txn Reference : " + transactionId);
        System.out.printf("Total Fare    : Rs. %.2f%n", totalFare); // Formats fare with 2 decimal places
        System.out.println("====================================================");
    }

    public void printSummaryLine() { // Prints one compact summary line for the bookings list
        Passenger primary = passengers.get(0); // Gets the first passenger as primary contact
        String passengerLabel = passengers.size() > 1 // Checks if multiple passengers are on this ticket
                ? primary.getName() + " (+" + (passengers.size() - 1) + ")" // Shows primary name plus extra passenger
                                                                            // count
                : primary.getName(); // Shows only the single passenger's name
        System.out.printf(
                "%-8s | %-18s | %-14s | %-10s | %-8s | %-10s -> %-10s | Seats: %-10s | Rs. %8.2f | %-15s | %s%n",
                pnr, passengerLabel, primary.getAadhaarNumber(), travelDate.format(DATE_FORMATTER), bus.getBusId(), // Formats
                                                                                                                    // date
                                                                                                                    // and
                                                                                                                    // retrieves
                                                                                                                    // Aadhaar/Bus
                                                                                                                    // ID
                bus.getSource(), bus.getDestination(), seatNumbers.toString(), totalFare, paymentStatus, status); // Converts
                                                                                                                  // seat
                                                                                                                  // list
                                                                                                                  // to
                                                                                                                  // text
    }
}

class BusBookingService {
    private final Map<String, Bus> buses = new LinkedHashMap<>();
    private final Map<String, Booking> bookings = new LinkedHashMap<>();
    private int pnrSequence = 1001;

    public void seedSampleBuses() { // Populates 12 sample intercity bus routes
        addBus(new Bus("BUS101", "GreenLine Express", "AC Sleeper", "Chennai", "Bengaluru", "22:00", 20, 850.00)); // Adds
                                                                                                                   // bus
                                                                                                                   // to
                                                                                                                   // map
        addBus(new Bus("BUS102", "Metro Travels", "AC Seater", "Chennai", "Madurai", "21:15", 24, 650.00)); // Adds bus
                                                                                                            // to map
        addBus(new Bus("BUS103", "CityLink Rapid", "Non-AC Seater", "Bengaluru", "Mysuru", "07:30", 28, 320.00)); // Adds
                                                                                                                  // bus
                                                                                                                  // to
                                                                                                                  // map
        addBus(new Bus("BUS104", "Highway King", "Volvo Multi", "Hyderabad", "Bengaluru", "20:45", 20, 1100.00)); // Adds
                                                                                                                  // bus
                                                                                                                  // to
                                                                                                                  // map
        addBus(new Bus("BUS105", "Deccan Royale", "Luxury Sleeper", "Pune", "Mumbai", "06:15", 24, 580.00)); // Adds bus
                                                                                                             // to map
        addBus(new Bus("BUS106", "Southern Star", "AC Sleeper", "Bengaluru", "Kochi", "21:30", 20, 1050.00)); // Adds
                                                                                                              // bus to
                                                                                                              // map
        addBus(new Bus("BUS107", "Kovai Express", "Electric AC", "Chennai", "Coimbatore", "22:45", 28, 780.00)); // Adds
                                                                                                                 // bus
                                                                                                                 // to
                                                                                                                 // map
        addBus(new Bus("BUS108", "Konkan Cruiser", "Volvo Multi", "Mumbai", "Goa", "20:00", 24, 1250.00)); // Adds bus
                                                                                                           // to map
        addBus(new Bus("BUS109", "Rajputana Travels", "AC Sleeper", "Delhi", "Jaipur", "23:10", 24, 720.00)); // Adds
                                                                                                              // bus to
                                                                                                              // map
        addBus(new Bus("BUS110", "Gujarat Glide", "Electric AC", "Ahmedabad", "Surat", "08:45", 32, 460.00)); // Adds
                                                                                                              // bus to
                                                                                                              // map
        addBus(new Bus("BUS111", "Coastal Connect", "AC Seater", "Hyderabad", "Vijayawada", "14:20", 28, 540.00)); // Adds
                                                                                                                   // bus
                                                                                                                   // to
                                                                                                                   // map
        addBus(new Bus("BUS112", "Bengaluru Dayliner", "Electric AC", "Bengaluru", "Chennai", "09:00", 28, 740.00)); // Adds
                                                                                                                     // bus
                                                                                                                     // to
                                                                                                                     // map
    }

    public void addBus(Bus bus) { // Stores a Bus object in the buses map keyed by its Bus ID
        buses.put(bus.getBusId(), bus); // Inserts bus using bus.getBusId() as the key
    }

    public void deleteBus(String busId) { // Removes a bus route from the buses map by its Bus ID
        String key = busId.trim().toUpperCase(); // Normalizes Bus ID before lookup
        Bus removed = buses.remove(key); // Removes matching entry and returns it (or null if absent)
        if (removed == null) {
            System.out.println("No bus route found with ID: " + key);
            return;
        }
        System.out.println("Deleted bus route " + removed.getBusId() + " (" + removed.getSource() + " -> " + removed.getDestination() + ")."); // Confirms deleted route details
    }

    public Bus findBusById(String busId) { // Searches for a bus by ID (case-insensitive)
        return buses.get(busId.trim().toUpperCase()); // Trims spaces and uppercases ID before map lookup
    }

    public Booking findBookingByPnr(String pnr) { // Searches for a booking by PNR (case-insensitive)
        return bookings.get(pnr.trim().toUpperCase()); // Trims spaces and uppercases PNR before map lookup
    }

    public void displayAllBuses() { // Prints a formatted table of every bus in the fleet
        if (buses.isEmpty()) { // Checks if no buses exist
            System.out.println("No buses available.");
            return;
        }
        printBusTableHeader(); // Prints column headings
        for (Bus bus : buses.values()) { // Iterates over all stored Bus objects
            bus.printSummaryRow(); // Prints each bus as a formatted row
        }
    }

    public void searchBuses(String source, String destination) { // Filters and prints buses matching source and
                                                                 // destination
        List<Bus> matches = new ArrayList<>();
        for (Bus bus : buses.values()) { // Loops through all buses
            if (bus.getSource().equalsIgnoreCase(source.trim()) // Matches source city ignoring case
                    && bus.getDestination().equalsIgnoreCase(destination.trim())) { // Matches destination city ignoring
                                                                                    // case
                matches.add(bus); // Adds matching bus to results list
            }
        }
        if (matches.isEmpty()) { // Checks if zero buses matched
            System.out.println("No buses found from " + source + " to " + destination + ".");
            return;
        }
        System.out.println("\nMatching Buses:");
        printBusTableHeader(); // Prints table column headers
        for (Bus bus : matches) {
            bus.printSummaryRow(); // Prints each matching bus row
        }
    }

    public Booking createBooking(Bus bus, LocalDate travelDate, String phone,
            List<Passenger> passengers, List<Integer> seatNumbers,
            String paymentMethod, String paymentStatus, String transactionId) { // Books seats, generates PNR, and saves
                                                                                // booking
        bus.bookSeats(seatNumbers); // Marks selected seats as booked on the bus
        String pnr = "PNR" + (pnrSequence++); // Generates sequential PNR like PNR1001
        double totalFare = bus.getFarePerSeat() * seatNumbers.size(); // Computes fare = seat price x number of seats
        Booking booking = new Booking(pnr, bus, travelDate, phone, passengers,
                seatNumbers, totalFare, paymentMethod, paymentStatus, transactionId);
        bookings.put(pnr, booking); // Saves the new booking into the bookings map
        return booking;
    }

    public void cancelBooking(String pnr) { // Cancels a booking by PNR and frees its seats
        Booking booking = findBookingByPnr(pnr); // Looks up the booking by PNR
        if (booking == null) {
            System.out.println("No booking found with PNR: " + pnr);
            return;
        }
        if ("CANCELLED".equals(booking.getStatus()) || "DECLINED".equals(booking.getStatus())) { // Checks if already cancelled or declined
            System.out.println("Booking " + booking.getPnr() + " is already " + booking.getStatus() + ".");
            return;
        }
        booking.getBus().releaseSeats(booking.getSeatNumbers()); // Frees the booked seats back onto the bus
        booking.markCancelled(); // Marks the booking status as CANCELLED
        System.out.printf("Booking %s cancelled. Seats %s released. Refund amount: Rs. %.2f%n",
                booking.getPnr(), booking.getSeatNumbers(), booking.getTotalFare()); // Prints refund summary using
                                                                                     // booking getters
    }

    public boolean displayPendingBookings() { // Prints all bookings waiting for Admin verification
        List<Booking> pending = new ArrayList<>();
        for (Booking booking : bookings.values()) { // Loops through all saved bookings
            if ("PENDING".equals(booking.getStatus())) { // Filters only PENDING bookings
                pending.add(booking); // Adds pending booking to list
            }
        }
        if (pending.isEmpty()) { // Checks if no pending bookings remain
            System.out.println("No pending bookings waiting for verification.");
            return false;
        }
        System.out.println("\n------------------------------------- PENDING VERIFICATIONS -------------------------------------");
        for (Booking booking : pending) {
            booking.printSummaryLine(); // Prints one summary row per pending booking
        }
        return true;
    }

    public void verifyBooking(String pnr, boolean approve) { // Admin confirms or declines a pending booking
        Booking booking = findBookingByPnr(pnr); // Looks up booking by PNR
        if (booking == null || !"PENDING".equals(booking.getStatus())) {
            System.out.println("Pending booking not found for PNR: " + pnr);
            return;
        }
        if (approve) {
            booking.markConfirmed(); // Updates status to CONFIRMED
            System.out.println("Booking " + booking.getPnr() + " CONFIRMED.");
        } else {
            booking.getBus().releaseSeats(booking.getSeatNumbers()); // Releases held seats back onto the bus
            booking.markDeclined(); // Updates status to DECLINED
            System.out.println("Booking " + booking.getPnr() + " DECLINED. Seats " + booking.getSeatNumbers() + " released.");
        }
    }

    public void displayAllBookings() { // Prints a summary line for every booking made
        if (bookings.isEmpty()) { // Checks if no bookings exist yet
            System.out.println("No bookings have been made yet.");
            return;
        }
        System.out.println(
                "\n----------------------------------------- ALL BOOKINGS -----------------------------------------");
        for (Booking booking : bookings.values()) { // Loops through all saved bookings
            booking.printSummaryLine(); // Prints one summary row per booking
        }
    }

    private void printBusTableHeader() { // Prints column headers for the bus listing table
        System.out.println(
                "\nBus ID   | Operator           | Type          | Route                        | Dep   | Seats | Fare");
        System.out.println(
                "-----------------------------------------------------------------------------------------------------");
    }
}
