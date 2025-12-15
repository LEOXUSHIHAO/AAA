package test.java;
import dao.SeatDao;
import dao.SeatDaoImpl;
import service.LoginService;

import java.util.Date;
import java.util.concurrent.CountDownLatch;

public class SeatConcurrentTest {
    public static void main(String[] args) throws InterruptedException {
        int threadCount = 5; // 5个并发线程
        CountDownLatch startLatch = new CountDownLatch(1); // 控制同时开始
        CountDownLatch endLatch = new CountDownLatch(threadCount);

        SeatDao seatDao = new SeatDaoImpl(); // 你的SeatDao实现类
        int targetSeatId = 1; // 测试的座位ID（确保初始状态为空闲）

        for (int i = 0; i < threadCount; i++) {
            new Thread(() -> {
                try {
                    startLatch.await(); // 等待所有线程就绪
                    boolean success = seatDao.occupySeat(targetSeatId);
                    System.out.println("线程" + Thread.currentThread().getId() + "占用结果：" + (success ? "成功" : "失败"));
                } catch (InterruptedException e) {
                    e.printStackTrace();
                } finally {
                    endLatch.countDown();
                }
            }).start();
        }

        // 所有线程准备好后，统一开始
        startLatch.countDown();
        endLatch.await(); // 等待所有线程执行完毕
        System.out.println("测试结束");
    }
}