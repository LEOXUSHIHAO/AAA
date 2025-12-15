import dao.UserDao;
import dao.UserDaoExtension;
import dao.UserDaoImpl;
import service.*;
import entity.User;
import entity.Seat;
import entity.CostRecord;

import service.*;

import java.sql.SQLException;
import java.util.Date;
import java.util.Scanner;
import java.util.InputMismatchException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;

import java.util.List;
import java.util.stream.Collectors;

public class Main {
    // 服务类初始化
    private static UserDao userDao = new UserDaoImpl();
    private static UserService userService = new UserService();
    private static LoginService loginService = new LoginService();
    private static LogoutService logoutService = new LogoutService();
    private static CostService costService = new CostService();
    private static SeatService seatService = new SeatService();
    private static Scanner scanner = new Scanner(System.in);
    private static User currentUser = null; // 保存当前登录用户
    private static BackupRestoreService backupService = new BackupRestoreService();
    private static UserBalanceSafeUpdate balanceUpdateService = new UserBalanceSafeUpdate();
    private static UserDaoExtension userDaoExtension = new UserDaoExtension();

    public static void main(String[] args) {
        System.out.println("===== 欢迎使用自助上机系统 =====");

        // 强制登录（未登录无法操作）
        if (!initialLogin()) {
            scanner.close();
            return;
        }

        // 登录成功后进入功能菜单循环
        while (true) {
            printMenu(); // 按权限显示菜单

            // 处理菜单选择输入错误
            int choice = -1;
            while (choice == -1) {
                try {
                    System.out.print("请选择功能（输入数字）：");
                    choice = scanner.nextInt();
                    scanner.nextLine(); // 清空缓冲区
                } catch (InputMismatchException e) {
                    System.out.println("输入错误：请输入数字（0-6）！");
                    scanner.nextLine(); // 清除错误输入
                }
            }

            // 按权限执行操作
            switch (choice) {
                case 1:
                    registerUser();
                    break;
                case 2:
                    userLogin();
                    break;
                case 3:
                    userLogout();
                    break;
                case 4:
                    checkBalance();
                    break;
                case 5:
                    checkUserCostRecords();
                    break;
                case 6:
                    if (currentUser.getUserType() == 1) {
                        checkTodayTotalCost();
                    } else {
                        System.out.println("权限不足：仅管理员可查看今日总消费！");
                    }

                    break;
                case 7:
                    if (currentUser.getUserType() == 1) {
                        doDatabaseBackup();
                    } else {
                        System.out.println("权限不足：仅管理员可执行备份！");
                    }
                    break;
                case 8:
                    if (currentUser.getUserType() == 1) {
                        doDatabaseRestore();
                    } else {
                        System.out.println("权限不足：仅管理员可执行恢复！");
                    }
                    break;
                case 9:
                    if (currentUser.getUserType() == 1) {
                        adminUpdateUserInfo();
                    }
                    break;


                case 10:
                    if (currentUser.getUserType() == 1) {
                        adminSafeRecharge();
                    } else {
                        System.out.println("权限不足！仅管理员可执行此操作。");
                    }
                    break;

                case 11:
                    if (currentUser.getUserType() == 1) {
                        adminLogicDeleteUser();
                    } else {
                        System.out.println("权限不足！仅管理员可执行此操作。");
                    }
                    break;

                case 0:
                    System.out.println("系统已退出，谢谢使用！");
                    scanner.close();
                    return;
                default:
                    System.out.println("无效选择，请输入0-8之间的数字！");
            }
            System.out.println("\n按回车键继续...");
            scanner.nextLine();
        }
    }
    // 新增：数据库备份方法
    private static void doDatabaseBackup() {
        System.out.println("\n----- 数据库备份 -----");
        // 生成带时间戳的默认文件名
        String defaultFileName = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + "_backup.sql";
        System.out.print("请输入备份文件名（默认：" + defaultFileName + "）：");
        String fileName = scanner.nextLine().trim();
        if (fileName.isEmpty()) {
            fileName = defaultFileName;
        }

        // 选择备份方式
        System.out.println("请选择备份方式：1. 不支持参数备份  2. 支持参数的备份");
        int method = scanner.nextInt();
        scanner.nextLine(); // 清空缓冲区

        if (method == 1) {
            String result = backupService.doSQLBackup(fileName);
            System.out.println(result);
        } else if (method == 2) {
            System.out.print("请输入额外备份参数（如--no-data仅备份结构）：");
            String params = scanner.nextLine().trim();
            String result = backupService.doClientBackup(fileName, params);
            System.out.println(result);
        } else {
            System.out.println("无效的备份方式！");
        }
    }

    // 新增：数据库恢复方法
    private static void doDatabaseRestore() {
        System.out.println("\n----- 数据库恢复 -----");
        System.out.print("请输入备份文件名（需在backup目录下）：");
        String fileName = scanner.nextLine().trim();

        // 确认恢复操作（危险操作二次确认）
        System.out.print("恢复将覆盖现有数据，是否继续？(y/n)：");
        String confirm = scanner.nextLine().trim();
        if (!"y".equalsIgnoreCase(confirm)) {
            System.out.println("已取消恢复操作！");
            return;
        }

        String result = backupService.doSQLRestore(fileName);
        System.out.println(result);
    }

    // 初始登录方法（核心修改：保持null参数，但UserService已兼容）
    private static boolean initialLogin() {
        while (true) {
            System.out.println("\n----- 系统登录 -----");
            try {
                System.out.print("请输入用户ID：");
                int userId = scanner.nextInt();
                scanner.nextLine(); // 处理换行符

                System.out.print("请输入密码：");
                String password = scanner.nextLine().trim();

                // 【关键调用】初始登录时currentUser为null，UserService已允许此场景
                User user = userService.getUserById(userId, null);
                if (user != null && user.getPassword().equals(password)) {
                    currentUser = user;
                    System.out.println("登录成功！欢迎你，" + user.getUserName() + "！");
                    return true;
                } else {
                    System.out.println("登录失败：用户ID或密码错误！");
                    if (!retryOrQuit("是否重新登录？")) {
                        return false;
                    }
                }
            } catch (InputMismatchException e) {
                System.out.println("输入错误：用户ID必须是数字！");
                scanner.nextLine();
                if (!retryOrQuit("是否重新登录？")) {
                    return false;
                }
            }
        }
    }

    // 用户注册（逻辑不变，依赖UserService的权限校验）
    private static void registerUser() {
        System.out.println("\n----- 用户注册 -----");
        int userId = -1;
        String username = null;
        String password = null;
        double balance = -1;

        // 获取用户ID
        while (userId == -1) {
            try {
                System.out.print("请输入用户ID（数字）：");
                userId = scanner.nextInt();
                scanner.nextLine();
                if (userId <= 0) {
                    System.out.println("用户ID必须是正整数！");
                    userId = -1;
                }
            } catch (InputMismatchException e) {
                System.out.println("输入错误：用户ID必须是数字！");
                scanner.nextLine();
            }
        }

        // 获取用户名
        while (username == null || username.trim().isEmpty()) {
            System.out.print("请输入用户名：");
            username = scanner.nextLine().trim();
            if (username.isEmpty()) {
                System.out.println("用户名不能为空！");
            }
        }

        // 获取密码
        while (password == null || password.trim().isEmpty()) {
            System.out.print("请输入密码：");
            password = scanner.nextLine().trim();
            if (password.isEmpty()) {
                System.out.println("密码不能为空！");
            }
        }

        // 获取初始余额
        while (balance == -1) {
            try {
                System.out.print("请输入初始余额（元）：");
                balance = scanner.nextDouble();
                scanner.nextLine();
                if (balance < 0) {
                    System.out.println("初始余额不能为负数！");
                    balance = -1;
                }
            } catch (InputMismatchException e) {
                System.out.println("输入错误：余额必须是数字！");
                scanner.nextLine();
            }
        }

        User newUser = new User(userId, username, password, balance, 0);
        boolean isSuccess = userService.addUser(newUser, currentUser);
        if (isSuccess) {
            System.out.println("注册成功！用户ID：" + userId + "，用户名：" + username);
        } else {
            System.out.println("注册失败！可能是权限不足或用户ID已存在");
        }
    }

    // 用户上机（逻辑不变）
    private static void userLogin() {
        System.out.println("\n----- 用户上机 -----");
        List<Seat> freeSeats = seatService.getSeatsByStatus(0, currentUser);

        if (freeSeats == null || freeSeats.isEmpty()) {
            System.out.println("当前无空闲座位，无法上机！");
            return;
        }

        System.out.println("当前空闲座位：");
        String freeSeatsInfo = freeSeats.stream()
                .map(Seat::getSeatNumber)
                .collect(Collectors.joining("、"));
        System.out.println(freeSeatsInfo);

        int seatId = -1;
        while (seatId == -1) {
            System.out.print("请选择座位号（例如A01）：");
            String seatNum = scanner.nextLine().trim();
            seatId = findSeatIdByNumber(freeSeats, seatNum);
            if (seatId == -1) {
                System.out.println("错误：该座位号不存在或已被占用！");
                if (!retryOrQuit("是否重新选择座位？")) {
                    return;
                }
            }
        }

        boolean isSuccess = loginService.recordLogin(currentUser, seatId);
        if (isSuccess) {
            System.out.println("上机成功！座位号：" + getSeatNumberById(freeSeats, seatId));
        } else {
            System.out.println("上机失败！请重试");
        }
    }

    // 用户下机（逻辑不变）
    private static void userLogout() {
        System.out.println("\n----- 用户下机 -----");
        int seatId = -1;

        while (seatId == -1) {
            System.out.print("请输入你占用的座位号：");
            String seatNum = scanner.nextLine().trim();
            List<Seat> occupiedSeats = seatService.getSeatsByStatus(1, currentUser);
            seatId = findSeatIdByNumber(occupiedSeats, seatNum);

            if (seatId == -1) {
                System.out.println("错误：该座位号不存在或未被你占用！");
                if (!retryOrQuit("是否重新输入？")) {
                    return;
                }
            }
        }

        boolean isSuccess = logoutService.logout(currentUser, seatId);
        if (isSuccess) {
            System.out.println("下机成功！已自动结算消费金额");
        } else {
            System.out.println("下机失败！请重试");
        }
    }

    // 查询余额（逻辑不变）
    private static void checkBalance() {
        System.out.println("\n----- 查询余额 -----");
        User user = userService.getUserById(currentUser.getUserId(), currentUser);
        if (user != null) {
            System.out.println("你的余额：" + user.getBalance() + " 元");
        } else {
            System.out.println("查询失败：用户信息不存在");
        }
    }

    // 查看个人消费记录（逻辑不变）
    private static void checkUserCostRecords() {
        System.out.println("\n----- 个人消费记录 -----");
        List<CostRecord> costRecords = costService.getCostRecordsByUserId(currentUser.getUserId(), currentUser);

        if (costRecords == null || costRecords.isEmpty()) {
            System.out.println("你暂无消费记录");
            return;
        }

        System.out.println("消费记录列表（按时间倒序）：");
        for (CostRecord record : costRecords) {
            System.out.println("记录ID：" + record.getRecordId() +
                    " | 消费金额：" + record.getCostAmount() + " 元" +
                    " | 消费时间：" + record.getCostTime() +
                    " | 座位ID：" + record.getSeatId());
        }
    }

    // 查看今日总消费（逻辑不变）
    private static void checkTodayTotalCost() {
        System.out.println("\n----- 今日总消费 -----");
        double totalCost = costService.getTodayTotalCost(currentUser);
        System.out.println("今日总消费金额：" + totalCost + " 元");
    }

    // 打印菜单（逻辑不变）
    private static void printMenu() {
        System.out.println("\n----- 功能菜单 -----");
        System.out.println("1. 用户注册");
        System.out.println("2. 用户上机（登录）");
        System.out.println("3. 用户下机");
        System.out.println("4. 查询余额");
        System.out.println("5. 查看个人消费记录");
        if (currentUser != null && currentUser.getUserType() == 1) {
            System.out.println("6. 查看今日总消费（管理员）");
            // 新增：管理员专属的备份、恢复选项
            System.out.println("7. 数据库备份（管理员）");
            System.out.println("8. 数据库恢复（管理员）");
            System.out.println("9. 更新用户基础信息（姓名/密码/用户类型）");
            System.out.println("10. 充值");
            System.out.println("11. 删除用户");


        }
        System.out.println("0. 退出系统");
    }

    // 重试或放弃工具方法（逻辑不变）
    private static boolean retryOrQuit(String message) {
        while (true) {
            System.out.print(message + "(y/n)：");
            String choice = scanner.nextLine().trim().toLowerCase();
            if (choice.equals("y")) {
                return true;
            } else if (choice.equals("n")) {
                System.out.println("已取消操作");
                return false;
            } else {
                System.out.println("输入无效，请输入y或n！");
            }
        }
    }

    // 座位号转ID工具方法（逻辑不变）
    private static int findSeatIdByNumber(List<Seat> seats, String seatNumber) {
        for (Seat seat : seats) {
            if (seat.getSeatNumber().equals(seatNumber)) {
                return seat.getSeatId();
            }
        }
        return -1;
    }

    // 座位ID转号工具方法（逻辑不变）
    private static String getSeatNumberById(List<Seat> seats, int seatId) {
        for (Seat seat : seats) {
            if (seat.getSeatId() == seatId) {
                return seat.getSeatNumber();
            }
        }
        return "";
    }

    // 管理员更新用户信息
    private static void adminUpdateUserInfo() {
        try {
            System.out.print("请输入要更新的用户ID：");
            int userId = scanner.nextInt();
            scanner.nextLine();

            User user = userDao.findById(userId,currentUser);
            if (user == null) {
                System.out.println("用户不存在");
                return;
            }

            System.out.print("请输入新用户名（原：" + user.getUserName() + "）：");
            String userName = scanner.nextLine();
            if (!userName.isEmpty()) {
                user.setUserName(userName);
            }

            System.out.print("请输入新密码（不修改请回车）：");
            String password = scanner.nextLine();
            if (!password.isEmpty()) {
                user.setPassword(password);
            }

            System.out.print("请输入用户类型（0-普通，1-管理员，原：" + user.getUserType() + "）：");
            String typeStr = scanner.nextLine();
            if (!typeStr.isEmpty()) {
                user.setUserType(Integer.parseInt(typeStr));
            }

            int affectedRows = userDao.updateUser(user, currentUser); // 先接收int类型的行数
            boolean success = affectedRows > 0; // 行数>0 → 更新成功（true），否则失败（false）

            System.out.println(success ? "用户信息更新成功" : "用户信息更新失败");
        } catch (InputMismatchException e) {
            System.out.println("输入格式错误！请输入正确的数字");
            scanner.nextLine();
        } catch (NumberFormatException e) {
            System.out.println("用户类型格式错误！请输入0或1");
        }
    }
    private static void adminSafeRecharge() {
        try {
            System.out.print("请输入用户ID：");
            int userId = scanner.nextInt(); // 补充分号
            System.out.print("请输入充值金额：");
            double amount = scanner.nextDouble(); // 修正方法名 + 补充分号
            scanner.nextLine(); // 清空输入缓冲区（避免后续读取异常）

            boolean success = balanceUpdateService.recharge(userId, amount, currentUser);
            System.out.println(success ? "充值成功" : "充值失败（用户不存在或系统错误）");
        } catch (InputMismatchException e) {
            System.out.println("输入格式错误！请输入正确的数字");
            scanner.nextLine();
        } catch (IllegalArgumentException e) {
            System.out.println("充值失败：" + e.getMessage());
        }
    }
    private static void adminLogicDeleteUser() {
        try {
            System.out.print("请输入要删除的用户ID：");
            int userId = scanner.nextInt();
            scanner.nextLine(); // 清空缓冲区

            // 1. 先查询用户是否存在（未被删除）
            User user = userDao.findById(userId, currentUser);
            if (user == null) {
                System.out.println("删除失败：用户不存在或已被删除");
                return;
            }
            // 2. 再判断用户是否已被逻辑删除（is_deleted=1）
            if (user.getIsDeleted() == 1) {
                System.out.println("删除失败：该用户已被删除，无法重复删除");
                return;
            }

            // 2. 执行逻辑删除
            int affectedRows = userDaoExtension.logicDeleteUser(userId, currentUser);

            if (affectedRows > 0) {
                System.out.println("用户逻辑删除成功（记录已保留，标记为已删除）");
            } else {
                // 理论上不会走到这里（因为上面已判断用户存在），做兼容处理
                System.out.println("删除失败：操作未生效");
            }

        } catch (InputMismatchException e) {
            System.out.println("输入格式错误！请输入数字ID");
            scanner.nextLine();
        } catch (SQLException e) {
            System.out.println("删除失败：" + e.getMessage()); // 捕获权限不足等错误
        }
    }
}