package Bai06;

import java.util.*;
import java.util.concurrent.*;
import java.lang.management.*;

class TicketPool {

    String roomName;
    int total;
    int sold = 0;

    public TicketPool(String name, int total) {
        this.roomName = name;
        this.total = total;
    }

    public synchronized boolean sellTicket(String counter) {

        if (sold >= total) return false;

        sold++;

        System.out.println(counter + " đã bán vé " + roomName + "-" + String.format("%03d", sold));

        return true;
    }

    public synchronized void addTickets(int count) {

        total += count;

        System.out.println("Đã thêm " + count + " vé vào phòng " + roomName);
    }

    public synchronized int getSold() {
        return sold;
    }

    public synchronized int getTotal() {
        return total;
    }
}

class BookingCounter implements Runnable {

    String name;
    List<TicketPool> rooms;
    boolean running = true;
    boolean paused = false;

    public BookingCounter(String name, List<TicketPool> rooms) {
        this.name = name;
        this.rooms = rooms;
    }

    public void pause() {
        paused = true;
    }

    public void resumeWork() {
        paused = false;
    }

    public void stop() {
        running = false;
    }

    public void run() {

        Random rand = new Random();

        System.out.println(name + " bắt đầu bán vé...");

        while (running) {

            if (paused) {
                try { Thread.sleep(500); } catch(Exception e){}
                continue;
            }

            TicketPool room = rooms.get(rand.nextInt(rooms.size()));

            room.sellTicket(name);

            try { Thread.sleep(500); } catch(Exception e){}
        }
    }
}

class DeadlockDetector implements Runnable {

    public void run() {

        ThreadMXBean bean = ManagementFactory.getThreadMXBean();

        long[] ids = bean.findDeadlockedThreads();

        if (ids == null) {
            System.out.println("Không phát hiện deadlock.");
        } else {
            System.out.println("Phát hiện deadlock!");
        }
    }
}

public class Bai06 {

    static ExecutorService executor;
    static List<TicketPool> rooms = new ArrayList<>();
    static List<BookingCounter> counters = new ArrayList<>();

    static boolean started = false;

    public static void startSimulation(int roomCount, int ticketsPerRoom, int counterCount) {

        executor = Executors.newFixedThreadPool(counterCount);

        rooms.clear();
        counters.clear();

        for (int i = 0; i < roomCount; i++) {

            char name = (char)('A' + i);

            rooms.add(new TicketPool(String.valueOf(name), ticketsPerRoom));
        }

        for (int i = 1; i <= counterCount; i++) {

            BookingCounter c = new BookingCounter("Quầy " + i, rooms);

            counters.add(c);

            executor.execute(c);
        }

        started = true;

        System.out.println("Đã khởi tạo hệ thống với " + roomCount + " phòng, "
                + (roomCount * ticketsPerRoom) + " vé, "
                + counterCount + " quầy.");
    }

    public static void pauseSimulation() {

        for (BookingCounter c : counters) {
            c.pause();
        }

        System.out.println("Đã tạm dừng tất cả quầy bán vé.");
    }

    public static void resumeSimulation() {

        for (BookingCounter c : counters) {
            c.resumeWork();
        }

        System.out.println("Đã tiếp tục hoạt động.");
    }

    public static void showStats() {

        System.out.println("\n=== THỐNG KÊ HIỆN TẠI ===");

        int revenue = 0;

        for (TicketPool r : rooms) {

            System.out.println("Phòng " + r.roomName + ": Đã bán "
                    + r.getSold() + "/" + r.getTotal() + " vé");

            revenue += r.getSold() * 250000;
        }

        System.out.println("Tổng doanh thu: " + revenue + " VNĐ");
    }

    public static void detectDeadlock() {

        System.out.println("Đang quét deadlock...");

        new DeadlockDetector().run();
    }

    public static void stopSystem() {

        for (BookingCounter c : counters) {
            c.stop();
        }

        executor.shutdownNow();

        System.out.println("Đang dừng hệ thống...");
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println("\n MENU ");
            System.out.println("1. Bắt đầu mô phỏng");
            System.out.println("2. Tạm dừng mô phỏng");
            System.out.println("3. Tiếp tục mô phỏng");
            System.out.println("4. Thêm vé vào phòng");
            System.out.println("5. Xem thống kê");
            System.out.println("6. Phát hiện deadlock");
            System.out.println("7. Thoát");

            int choice = sc.nextInt();

            switch (choice) {

                case 1:

                    System.out.print("Số phòng: ");
                    int rooms = sc.nextInt();

                    System.out.print("Số vé mỗi phòng: ");
                    int tickets = sc.nextInt();

                    System.out.print("Số quầy: ");
                    int counters = sc.nextInt();

                    startSimulation(rooms, tickets, counters);

                    break;

                case 2:

                    pauseSimulation();

                    break;

                case 3:

                    resumeSimulation();

                    break;

                case 4:

                    System.out.print("Chọn phòng (A,B,C...): ");
                    String name = sc.next();

                    System.out.print("Số vé thêm: ");
                    int add = sc.nextInt();

                    for (TicketPool r : Bai06.rooms) {
                        if (r.roomName.equalsIgnoreCase(name)) {
                            r.addTickets(add);
                        }
                    }

                    break;

                case 5:

                    showStats();

                    break;

                case 6:

                    detectDeadlock();

                    break;

                case 7:

                    stopSystem();

                    return;
            }
        }
    }
}