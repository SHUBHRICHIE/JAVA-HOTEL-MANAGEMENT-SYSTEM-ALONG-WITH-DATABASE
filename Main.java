import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Scanner;

public class Main {
    static Scanner sc = new Scanner(System.in);

    static String ask(String label) {
        System.out.print(label + ": ");
        return sc.nextLine().trim();
    }

    static int askInt(String label) {
        return Integer.parseInt(ask(label));
    }

    // Returns the tariff of a room, or -1 if the room does not exist
    static double getTariff(String roomNo) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(
                     "SELECT tariff FROM rooms WHERE room_no=?")) {
            pst.setString(1, roomNo);
            ResultSet rs = pst.executeQuery();
            return rs.next() ? rs.getDouble("tariff") : -1;
        }
    }

    static void book() throws SQLException {
        int guestId = askInt("Guest ID");
        String roomNo = ask("Room No");
        LocalDate in = LocalDate.parse(ask("Check-in (yyyy-mm-dd)"));
        LocalDate out = LocalDate.parse(ask("Check-out (yyyy-mm-dd)"));
        int nights = (int) ChronoUnit.DAYS.between(in, out);
        double tariff = getTariff(roomNo);
        if (nights <= 0) {
            System.out.println("Check-out must be after check-in.");
        } else if (tariff < 0) {
            System.out.println("Room not found.");
        } else {
            System.out.println("Nights: " + nights + ", Bill: " + nights * tariff);
            HotelLogic.addBooking(guestId, roomNo, Date.valueOf(in),
                    Date.valueOf(out), nights, nights * tariff);
        }
    }

    public static void main(String[] args) {
        System.out.println("===== HOTEL LOGIN =====");
        if (!HotelLogic.checkLogin(ask("Username"), ask("Password"))) {
            System.out.println("Login failed!");
            return;
        }
        String choice;
        do {
            System.out.println("\n===== HOTEL MANAGEMENT =====");
            System.out.println("1. Add Room\n2. Add Guest\n3. Display Rooms");
            System.out.println("4. Display Available Rooms\n5. Display Guests\n6. Book Room");
            System.out.println("7. Checked-In Guests\n8. Checkout\n9. Dashboard\n0. Exit");
            choice = ask("Enter your choice");
            try {
                switch (choice) {
                    case "1":
                        HotelLogic.addRoom(ask("Room No"), ask("Room Type"), askInt("Floor"),
                                askInt("Capacity"), Double.parseDouble(ask("Tariff per night")),
                                ask("Amenities"));
                        break;
                    case "2":
                        HotelLogic.addGuest(ask("Name"), ask("Email"), ask("Phone"),
                                ask("ID Proof Type"), askInt("Number of guests"),
                                ask("ID file name"));
                        break;
                    case "3": HotelLogic.displayRooms(); break;
                    case "4": HotelLogic.displayAvailableRooms(); break;
                    case "5": HotelLogic.displayGuests(); break;
                    case "6": book(); break;
                    case "7": HotelLogic.displayCheckedInGuests(); break;
                    case "8": HotelLogic.checkoutBooking(askInt("Booking ID")); break;
                    case "9": HotelLogic.displayDashboard(); break;
                    case "0": System.out.println("Thank You!"); break;
                    default: System.out.println("Invalid Choice!");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (!choice.equals("0"));
    }
}
