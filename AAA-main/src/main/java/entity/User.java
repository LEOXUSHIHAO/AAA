package entity;

/**
 * 用户实体类：对应数据库user表
 */
public class User {
    // 属性（与数据库字段一一对应）
    private int userId;         // 用户ID（主键）
    private String userName;    // 用户名
    private String password;    // 密码
    private double balance;     // 余额
    private int userType;       // 用户类型：1=管理员，0=普通用户
    private int isDeleted;
    // 无参构造（必须，反射/ORM需要）
    public User() {
    }

    // 全参构造（方便创建对象）
    public User(int userId, String userName, String password, double balance, int userType) {
        this.userId = userId;
        this.userName = userName;
        this.password = password;
        this.balance = balance;
        this.userType = userType;
    }

    // 部分参构造（比如新增用户时，ID自增无需传入）
    public User(String userName, String password, double balance, int userType) {
        this.userName = userName;
        this.password = password;
        this.balance = balance;
        this.userType = userType;
    }

    // getter/setter方法（全量）
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public int getUserType() {
        return userType;
    }

    public void setUserType(int userType) {
        this.userType = userType;
    }

    // 生成getter和setter方法
    public int getIsDeleted() {
        return isDeleted;
    }
    public void setIsDeleted(int isDeleted) {
        this.isDeleted = isDeleted;
    }
    // toString()方法（方便打印对象信息，调试用）
    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", userName='" + userName + '\'' +
                ", balance=" + balance +
                ", userType=" + (userType == 1 ? "管理员" : "普通用户") +
                '}';
    }
}