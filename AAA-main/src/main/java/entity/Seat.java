package entity;

/**
 * 座位实体类：对应数据库seat表
 */
public class Seat {
    // 属性
    private int seatId;         // 座位ID（主键）
    private String seatNumber;  // 座位编号（如：A01、B02）
    private int seatType;       // 座位类型（关联rate表的seat_type）
    private int status;         // 座位状态：0=空闲，1=占用
    private int userId;         // 占用的用户ID（空闲时为0）

    // 无参构造
    public Seat() {
    }

    // 全参构造
    public Seat(int seatId, String seatNumber, int seatType, int status, int userId) {
        this.seatId = seatId;
        this.seatNumber = seatNumber;
        this.seatType = seatType;
        this.status = status;
        this.userId = userId;
    }

    // 部分参构造（新增座位时，ID自增、状态默认空闲、用户ID默认0）
    public Seat(String seatNumber, int seatType) {
        this.seatNumber = seatNumber;
        this.seatType = seatType;
        this.status = 0; // 空闲
        this.userId = 0; // 无用户
    }

    // getter/setter方法
    public int getSeatId() {
        return seatId;
    }

    public void setSeatId(int seatId) {
        this.seatId = seatId;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public int getSeatType() {
        return seatType;
    }

    public void setSeatType(int seatType) {
        this.seatType = seatType;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    // toString()方法
    @Override
    public String toString() {
        return "Seat{" +
                "seatId=" + seatId +
                ", seatNumber='" + seatNumber + '\'' +
                ", seatType=" + seatType +
                ", status=" + (status == 0 ? "空闲" : "占用") +
                ", userId=" + userId +
                '}';
    }
}