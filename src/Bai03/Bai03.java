package Bai03;

import java.util.LinkedList;
import java.util.Queue;

class TicketPool {

    String roomName;
    Queue<String> tickets = new LinkedList<>();
    int nextNumber = 1;

    public TicketPool(String roomName, int initial) {
        this.roomName = roomName;

        for (int i = 0; i < initial; i++) {
            tickets.add(roomName + "-" + String.format("%03d", nextNumber++));
        }
    }

    public synchronized String sellTicket() {

        if (tickets.isEmpty()) {
            return null;
        }

        return tickets.poll();
    }

    public synchronized void addTickets(int count) {

        for (int i = 0; i < count; i++) {
            tickets.add(roomName + "-" + String.format("%03d", nextNumber++));
        }

        System.out.println("Nhà cung cấp: Đã thêm " + count + " vé vào phòng " + roomName);
    }

    public synchronized int remaining() {
        return tickets.size();
    }
}

class BookingCounter implements Runnable {

    String name;
    TicketPool pool;
    int sold = 0;

    public BookingCounter(String name, TicketPool pool) {
        this.name = name;
        this.pool = pool;
    }

    public int getSold() {
        return sold;
    }

    @Override
    public void run() {

        while (true) {

            String ticket = pool.sellTicket();

            if (ticket != null) {
                sold++;
                System.out.println(name + " đã bán vé " + ticket);
            }

            try {
                Thread.sleep(500);
            } catch (Exception e) {
            }
        }
    }
}

class TicketSupplier implements Runnable {

    TicketPool roomA;
    TicketPool roomB;
    int supplyCount;
    int interval;
    int rounds;

    public TicketSupplier(TicketPool roomA, TicketPool roomB, int supplyCount, int interval, int rounds) {
        this.roomA = roomA;
        this.roomB = roomB;
        this.supplyCount = supplyCount;
        this.interval = interval;
        this.rounds = rounds;
    }

    @Override
    public void run() {

        for (int i = 0; i < rounds; i++) {

            try {
                Thread.sleep(interval);
            } catch (Exception e) {
            }

            roomA.addTickets(supplyCount);
            roomB.addTickets(supplyCount);
        }
    }
}

public class Bai03 {

    public static void main(String[] args) throws Exception {

        TicketPool roomA = new TicketPool("A", 5);
        TicketPool roomB = new TicketPool("B", 5);

        BookingCounter counter1 = new BookingCounter("Quầy 1", roomA);
        BookingCounter counter2 = new BookingCounter("Quầy 2", roomB);

        Thread t1 = new Thread(counter1);
        Thread t2 = new Thread(counter2);

        TicketSupplier supplier = new TicketSupplier(roomA, roomB, 3, 3000, 3);
        Thread supplierThread = new Thread(supplier);

        t1.start();
        t2.start();
        supplierThread.start();

        Thread.sleep(12000);

        System.out.println("\nKẾT THÚC");
        System.out.println("Quầy 1 bán được: " + counter1.getSold() + " vé");
        System.out.println("Quầy 2 bán được: " + counter2.getSold() + " vé");

        System.out.println("Vé còn lại phòng A: " + roomA.remaining());
        System.out.println("Vé còn lại phòng B: " + roomB.remaining());

        System.exit(0);
    }
}