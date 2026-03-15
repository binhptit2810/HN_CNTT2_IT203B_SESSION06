package Bai05;

import java.util.*;

class Ticket {
    String ticketId;
    String roomName;

    boolean isSold = false;
    boolean isHeld = false;
    boolean isVIP = false;

    long holdExpiryTime = 0;
    String heldBy = null;

    public Ticket(String id, String room) {
        ticketId = id;
        roomName = room;
    }
}

class TicketPool {

    String roomName;
    List<Ticket> tickets = new ArrayList<>();

    public TicketPool(String roomName, int capacity) {
        this.roomName = roomName;

        for (int i = 1; i <= capacity; i++) {
            tickets.add(new Ticket(roomName + "-" + String.format("%03d", i), roomName));
        }
    }

    public synchronized Ticket holdTicket(String counterName, boolean vip) {

        for (Ticket t : tickets) {

            if (!t.isSold && !t.isHeld) {

                t.isHeld = true;
                t.isVIP = vip;
                t.heldBy = counterName;
                t.holdExpiryTime = System.currentTimeMillis() + 5000;

                System.out.println(counterName + ": Đã giữ vé " + t.ticketId +
                        (vip ? " (VIP)" : "") + ". Vui lòng thanh toán trong 5s");

                return t;
            }
        }

        return null;
    }

    public synchronized void sellHeldTicket(String counterName, Ticket ticket) {

        if (ticket == null) return;

        if (ticket.isHeld && !ticket.isSold && counterName.equals(ticket.heldBy)) {

            ticket.isSold = true;
            ticket.isHeld = false;

            System.out.println(counterName + ": Thanh toán thành công vé " + ticket.ticketId);
        }
    }

    public synchronized void releaseExpiredTickets() {

        long now = System.currentTimeMillis();

        for (Ticket t : tickets) {

            if (t.isHeld && !t.isSold && t.holdExpiryTime < now) {

                System.out.println("TimeoutManager: Vé " + t.ticketId +
                        " hết hạn giữ, đã trả lại kho");

                t.isHeld = false;
                t.heldBy = null;
                t.isVIP = false;
            }
        }
    }
}

class BookingCounter implements Runnable {

    String name;
    List<TicketPool> pools;
    Random rand = new Random();

    public BookingCounter(String name, List<TicketPool> pools) {
        this.name = name;
        this.pools = pools;
    }

    public void run() {

        while (true) {

            TicketPool pool = pools.get(rand.nextInt(pools.size()));
            boolean vip = rand.nextBoolean();

            Ticket t = pool.holdTicket(name, vip);

            if (t != null) {

                try {
                    Thread.sleep(3000);
                } catch (Exception e) {}

                if (rand.nextBoolean()) {
                    pool.sellHeldTicket(name, t);
                }
            }

            try {
                Thread.sleep(1000);
            } catch (Exception e) {}
        }
    }
}

class TimeoutManager implements Runnable {

    List<TicketPool> pools;

    public TimeoutManager(List<TicketPool> pools) {
        this.pools = pools;
    }

    public void run() {

        while (true) {

            for (TicketPool p : pools) {
                p.releaseExpiredTickets();
            }

            try {
                Thread.sleep(1000);
            } catch (Exception e) {}
        }
    }
}

public class Bai05 {

    public static void main(String[] args) {

        TicketPool roomA = new TicketPool("A", 5);
        TicketPool roomB = new TicketPool("B", 5);
        TicketPool roomC = new TicketPool("C", 5);

        List<TicketPool> pools = Arrays.asList(roomA, roomB, roomC);

        for (int i = 1; i <= 5; i++) {
            new Thread(new BookingCounter("Quầy " + i, pools)).start();
        }

        new Thread(new TimeoutManager(pools)).start();
    }
}