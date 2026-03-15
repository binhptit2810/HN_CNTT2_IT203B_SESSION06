package Bai02;

import java.util.LinkedList;
import java.util.Queue;

class TicketPool {

    String roomName;
    Queue<String> tickets = new LinkedList<>();
    int nextNumber = 1;

    public TicketPool(String roomName, int total) {
        this.roomName = roomName;
        for (int i = 1; i <= total; i++) {
            tickets.add(roomName + "-" + String.format("%03d", i));
            nextNumber++;
        }
    }

    public synchronized String sellTicket(String counterName) {

        while (tickets.isEmpty()) {
            try {
                System.out.println(counterName + ": Hết vé phòng " + roomName + ", đang chờ...");
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        String ticket = tickets.poll();
        System.out.println(counterName + " bán vé " + ticket);
        return ticket;
    }

    public synchronized void addTickets(int amount) {

        for (int i = 0; i < amount; i++) {
            String ticket = roomName + "-" + String.format("%03d", nextNumber++);
            tickets.add(ticket);
        }

        System.out.println("Nhà cung cấp: Đã thêm " + amount + " vé vào phòng " + roomName);

        notifyAll();
    }
}

class BookingCounter implements Runnable {

    String name;
    TicketPool pool;

    public BookingCounter(String name, TicketPool pool) {
        this.name = name;
        this.pool = pool;
    }

    @Override
    public void run() {

        while (true) {

            pool.sellTicket(name);

            try {
                Thread.sleep(700);
            } catch (Exception e) {
            }
        }
    }
}

class Supplier implements Runnable {

    TicketPool pool;

    public Supplier(TicketPool pool) {
        this.pool = pool;
    }

    @Override
    public void run() {

        try {
            Thread.sleep(5000);
        } catch (Exception e) {
        }

        pool.addTickets(3);
    }
}

public class Bai02 {

    public static void main(String[] args) {

        TicketPool roomA = new TicketPool("A", 5);
        TicketPool roomB = new TicketPool("B", 5);

        Thread counter1 = new Thread(new BookingCounter("Quầy 1", roomA));
        Thread counter2 = new Thread(new BookingCounter("Quầy 2", roomB));

        Thread supplier = new Thread(new Supplier(roomA));

        counter1.start();
        counter2.start();
        supplier.start();
    }
}