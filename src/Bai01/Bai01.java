package Bai01;

import java.util.LinkedList;
import java.util.Queue;

class TicketPool {
    String roomName;
    Queue<String> tickets = new LinkedList<>();

    public TicketPool(String roomName, int total) {
        this.roomName = roomName;
        for (int i = 1; i <= total; i++) {
            tickets.add(roomName + "-" + String.format("%03d", i));
        }
    }

    public String getTicket() {
        return tickets.poll();
    }

    public void returnTicket(String ticket) {
        if (ticket != null) {
            tickets.add(ticket);
        }
    }
}

class BookingCounter implements Runnable {

    String name;
    TicketPool roomA;
    TicketPool roomB;
    boolean reverse;

    public BookingCounter(String name, TicketPool roomA, TicketPool roomB, boolean reverse) {
        this.name = name;
        this.roomA = roomA;
        this.roomB = roomB;
        this.reverse = reverse;
    }

    public void sellCombo() {

        if (!reverse) {

            synchronized (roomA) {

                String ticketA = roomA.getTicket();
                System.out.println(name + ": Đã lấy vé " + ticketA);

                try { Thread.sleep(500); } catch (Exception e) {}

                synchronized (roomB) {

                    String ticketB = roomB.getTicket();

                    if (ticketA != null && ticketB != null) {
                        System.out.println(name + " bán combo thành công: " + ticketA + " & " + ticketB);
                    } else {
                        roomA.returnTicket(ticketA);
                        roomB.returnTicket(ticketB);
                        System.out.println(name + ": Bán combo thất bại");
                    }
                }
            }

        } else {

            synchronized (roomB) {

                String ticketB = roomB.getTicket();
                System.out.println(name + ": Đã lấy vé " + ticketB);

                try { Thread.sleep(500); } catch (Exception e) {}

                synchronized (roomA) {

                    String ticketA = roomA.getTicket();

                    if (ticketA != null && ticketB != null) {
                        System.out.println(name + " bán combo thành công: " + ticketA + " & " + ticketB);
                    } else {
                        roomA.returnTicket(ticketA);
                        roomB.returnTicket(ticketB);
                        System.out.println(name + ": Bán combo thất bại");
                    }
                }
            }
        }
    }

    @Override
    public void run() {
        sellCombo();
    }
}

public class Bai01 {

    public static void main(String[] args) {

        TicketPool roomA = new TicketPool("A", 2);
        TicketPool roomB = new TicketPool("B", 2);

        BookingCounter counter1 = new BookingCounter("Quầy 1", roomA, roomB, false);
        BookingCounter counter2 = new BookingCounter("Quầy 2", roomA, roomB, true);

        Thread t1 = new Thread(counter1);
        Thread t2 = new Thread(counter2);

        t1.start();
        t2.start();
    }
}