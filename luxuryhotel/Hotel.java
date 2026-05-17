package luxuryhotel;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
interface Displayable {
    void displayInfo();
}
// Abstract 
abstract class Person implements Displayable {
    protected String name;

    public Person(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
class Room {
    private int number;
    private String category;
    private double price;
    private boolean booked;

    public Room(int number, String category, double price) {
        this.number = number;
        this.category = category;
        this.price = price;
        this.booked = false;
    }

    public int getNumber() { return number; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public boolean isBooked() { return booked; }

    public boolean book() {
        if (booked) {
            return false;
        }
        booked = true;
        return true;
    }
    public void checkout() {
        booked = false;
    }
    @Override
    public String toString() {
        String status = booked ? "Booked" : "Available";
        return String.format("Room %d (%s) - $%.2f - %s", number, category, price, status);
    }
}
class Guest extends Person {
    private Room room;

    public Guest(String name) {
        super(name);
    }

    @Override
    public void displayInfo() {
        if (room == null) {
            System.out.println("Guest: " + name + " - No room assigned.");
        } else {
            System.out.println("Guest: " + name + " - Room " + room.getNumber());
        }
    }
    public boolean checkIn(Room r) {
        if (r == null) {
            System.out.println("No such room.");
            return false;
        }
        if (r.book()) {
            this.room = r;
            System.out.println(name + " checked in to Room " + r.getNumber());
            return true;
        } else {
            System.out.println("Room " + r.getNumber() + " is unavailable.");
            return false;
        }
    }
    public void checkOut() {
        if (room != null) {
            room.checkout();
            System.out.println(name + " checked out from Room " + room.getNumber());
            room = null;
        } else {
            System.out.println(name + " has no room to check out from.");
        }
    }
    public Room getRoom() { return room; }
}
class Staff extends Person {
    private String role;

    public Staff(String name, String role) {
        super(name);
        this.role = role;
    }

    @Override
    public void displayInfo() {
        System.out.println("Staff: " + name + " (" + role + ")");
    }
}
public class Hotel {
    private List<Room> rooms;

    public Hotel() {
        rooms = new ArrayList<>();
    }

    public void addRoom(Room r) {
        rooms.add(r);
    }
    public void showAvailableRooms() {
        System.out.println("\n--- Available Rooms ---");
        boolean any = false;
        for (Room r : rooms) {
            if (!r.isBooked()) {
                System.out.println(r);
                any = true;
            }
        }
        if (!any) {
            System.out.println("No rooms available.");
        }
    }

    public Room findRoom(int number) {
        for (Room r : rooms) {
            if (r.getNumber() == number) {
                return r;
            }
        }
        return null;
    }

    public static void main(String[] args) {
        Hotel hotel = new Hotel();
        // Add some sample rooms
        hotel.addRoom(new Room(101, "Suite", 500));
        hotel.addRoom(new Room(102, "Deluxe", 300));
        hotel.addRoom(new Room(103, "Standard", 150));

        Scanner scanner = new Scanner(System.in);
        boolean continueBooking = true;

        while (continueBooking) {
            System.out.print("\nEnter guest name (or type exit to quit): ");
            String guestName = scanner.nextLine().trim();
            if (guestName.equalsIgnoreCase("exit")) {
                break;
            }
            if (guestName.isEmpty()) {
                System.out.println("Name cannot be empty.");
                continue;
            }

            Guest guest = new Guest(guestName);
            hotel.showAvailableRooms();

            System.out.print("\nEnter room number to book: ");
            String roomInput = scanner.nextLine().trim();

            // Handle non-numeric input gracefully
            int roomNumber;
            try {
                roomNumber = Integer.parseInt(roomInput);
            } catch (NumberFormatException e) {
                System.out.println("Error: please enter a valid room number (numbers only).");
                continue;
            }

            Room chosenRoom = hotel.findRoom(roomNumber);
            if (chosenRoom == null) {
                System.out.println("Room " + roomNumber + " does not exist.");
                continue;
            }
            if (chosenRoom.isBooked()) {
                System.out.println("Room " + roomNumber + " is unavailable.");
                continue;
            }
            boolean success = guest.checkIn(chosenRoom);
            if (!success) {
                // booking failed (room was unavailable), go back to start
                continue;
            }
            guest.displayInfo();
            
            System.out.print("\nCheck out now? (yes/no): ");
            String answer = scanner.nextLine().trim().toLowerCase();
            if (answer.equals("yes") || answer.equals("y")) {
                guest.checkOut();
            } else {
                System.out.println(guest.getName() + " remains checked in.");
            }

            System.out.print("\nBook another guest? (yes/no): ");
            String cont = scanner.nextLine().trim().toLowerCase();
            if (!cont.equals("yes") && !cont.equals("y")) {
                continueBooking = false;
            }
        }

        scanner.close();
        System.out.println("\nThank you for using our hotel!");
    }
}
