import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class hotelReservationSystem {

    static class Room {
        int roomNumber;
        String category;
        double price;
        boolean booked;

        Room(int roomNumber, String category, double price) {
            this.roomNumber = roomNumber;
            this.category = category;
            this.price = price;
            this.booked = false;
        }
    }

    static class Reservation {
        String reservationId;
        String guestName;
        String phone;
        int roomNumber;
        String category;
        double price;
        boolean paid;

        Reservation(String reservationId, String guestName, String phone, int roomNumber, String category, double price, boolean paid) {
            this.reservationId = reservationId;
            this.guestName = guestName;
            this.phone = phone;
            this.roomNumber = roomNumber;
            this.category = category;
            this.price = price;
            this.paid = paid;
        }

        String toFileString() {
            return reservationId + "|" + guestName + "|" + phone + "|" + roomNumber + "|" + category + "|" + price + "|" + paid;
        }

        static Reservation fromFileString(String line) {
            String[] parts = line.split("\\|");
            if (parts.length != 7) return null;

            return new Reservation(
                    parts[0],
                    parts[1],
                    parts[2],
                    Integer.parseInt(parts[3]),
                    parts[4],
                    Double.parseDouble(parts[5]),
                    Boolean.parseBoolean(parts[6])
            );
        }
    }

    private static final List<Room> rooms = new ArrayList<>();
    private static final List<Reservation> reservations = new ArrayList<>();
    private static final String FILE_NAME = "reservations.txt";
    private static int reservationCounter = 1001;

    public static void main(String[] args) {
        initializeRooms();
        loadReservations();

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== Hotel Reservation System =====");
            System.out.println("1. View Available Rooms");
            System.out.println("2. Book Room");
            System.out.println("3. Cancel Reservation");
            System.out.println("4. View Reservation Details");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");

            int choice = readInt(sc);

            switch (choice) {
                case 1 -> viewAvailableRooms();
                case 2 -> bookRoom(sc);
                case 3 -> cancelReservation(sc);
                case 4 -> viewReservationDetails(sc);
                case 5 -> {
                    saveReservations();
                    System.out.println("Exiting program...");
                    sc.close();
                    return;
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void initializeRooms() {
        rooms.clear();
        rooms.add(new Room(101, "Standard", 2000));
        rooms.add(new Room(102, "Standard", 2000));
        rooms.add(new Room(201, "Deluxe", 3500));
        rooms.add(new Room(202, "Deluxe", 3500));
        rooms.add(new Room(301, "Suite", 6000));
        rooms.add(new Room(302, "Suite", 6000));
    }

    private static void loadReservations() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        reservations.clear();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int maxId = 1000;

            while ((line = br.readLine()) != null) {
                Reservation r = Reservation.fromFileString(line);
                if (r != null) {
                    reservations.add(r);
                    markRoomBooked(r.roomNumber);

                    try {
                        int idNum = Integer.parseInt(r.reservationId.replace("R", ""));
                        if (idNum > maxId) maxId = idNum;
                    } catch (Exception ignored) {}
                }
            }

            reservationCounter = maxId + 1;
        } catch (IOException e) {
            System.out.println("Error loading reservations: " + e.getMessage());
        }
    }

    private static void saveReservations() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Reservation r : reservations) {
                bw.write(r.toFileString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving reservations: " + e.getMessage());
        }
    }

    private static void viewAvailableRooms() {
        boolean found = false;
        System.out.println("\n===== Available Rooms =====");
        for (Room room : rooms) {
            if (!room.booked) {
                System.out.println("Room No: " + room.roomNumber +
                        " | Category: " + room.category +
                        " | Price: ₹" + room.price);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No rooms available.");
        }
    }

    private static void bookRoom(Scanner sc) {
        System.out.print("Enter guest name: ");
        String guestName = sc.nextLine().trim();
        while (guestName.isEmpty()) {
            System.out.print("Guest name cannot be empty. Enter again: ");
            guestName = sc.nextLine().trim();
        }

        System.out.print("Enter phone number: ");
        String phone = sc.nextLine().trim();
        while (phone.isEmpty()) {
            System.out.print("Phone number cannot be empty. Enter again: ");
            phone = sc.nextLine().trim();
        }

        System.out.print("Enter room category (Standard/Deluxe/Suite): ");
        String category = sc.nextLine().trim();

        Room selectedRoom = null;
        for (Room room : rooms) {
            if (!room.booked && room.category.equalsIgnoreCase(category)) {
                selectedRoom = room;
                break;
            }
        }

        if (selectedRoom == null) {
            System.out.println("No available room found in this category.");
            return;
        }

        System.out.println("Selected Room: " + selectedRoom.roomNumber + " | Price: ₹" + selectedRoom.price);
        System.out.print("Proceed with payment? (yes/no): ");
        String confirm = sc.nextLine().trim();

        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("Booking cancelled.");
            return;
        }

        selectedRoom.booked = true;
        String reservationId = "R" + reservationCounter++;

        Reservation reservation = new Reservation(
                reservationId,
                guestName,
                phone,
                selectedRoom.roomNumber,
                selectedRoom.category,
                selectedRoom.price,
                true
        );

        reservations.add(reservation);
        saveReservations();

        System.out.println("Payment successful.");
        System.out.println("Room booked successfully.");
        System.out.println("Reservation ID: " + reservationId);
    }

    private static void cancelReservation(Scanner sc) {
        System.out.print("Enter reservation ID to cancel: ");
        String reservationId = sc.nextLine().trim();

        Reservation target = null;
        for (Reservation r : reservations) {
            if (r.reservationId.equalsIgnoreCase(reservationId)) {
                target = r;
                break;
            }
        }

        if (target == null) {
            System.out.println("Reservation not found.");
            return;
        }

        reservations.remove(target);
        markRoomAvailable(target.roomNumber);
        saveReservations();

        System.out.println("Reservation cancelled successfully.");
    }

    private static void viewReservationDetails(Scanner sc) {
        System.out.print("Enter reservation ID: ");
        String reservationId = sc.nextLine().trim();

        for (Reservation r : reservations) {
            if (r.reservationId.equalsIgnoreCase(reservationId)) {
                System.out.println("\n===== Reservation Details =====");
                System.out.println("Reservation ID : " + r.reservationId);
                System.out.println("Guest Name     : " + r.guestName);
                System.out.println("Phone          : " + r.phone);
                System.out.println("Room Number    : " + r.roomNumber);
                System.out.println("Category       : " + r.category);
                System.out.println("Price          : ₹" + r.price);
                System.out.println("Paid           : " + (r.paid ? "Yes" : "No"));
                return;
            }
        }

        System.out.println("Reservation not found.");
    }

    private static void markRoomBooked(int roomNumber) {
        for (Room room : rooms) {
            if (room.roomNumber == roomNumber) {
                room.booked = true;
                return;
            }
        }
    }

    private static void markRoomAvailable(int roomNumber) {
        for (Room room : rooms) {
            if (room.roomNumber == roomNumber) {
                room.booked = false;
                return;
            }
        }
    }

    private static int readInt(Scanner sc) {
        while (!sc.hasNextInt()) {
            System.out.print("Enter a valid number: ");
            sc.next();
        }
        int value = sc.nextInt();
        sc.nextLine(); // clear buffer
        return value;
    }
}