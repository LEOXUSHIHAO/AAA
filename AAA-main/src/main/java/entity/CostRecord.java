package entity;

import java.util.Date;

/**
 * 消费记录实体类：对应数据库cost_record表
 */
public class CostRecord {
    // 属性
    private int recordId;       // 记录ID（主键）
    private int userId;         // 关联用户ID
    private double costAmount;  // 消费金额
    private Date costTime;      // 消费时间
    private int seatId;// 关联座位ID
    private int payStatus;

    // 无参构造
    public CostRecord(int userId, double costAmount, int seatId, int i) {
    }

    // 全参构造
    public CostRecord(int recordId, int userId, double costAmount, Date costTime, int seatId) {
        this.recordId = recordId;
        this.userId = userId;
        this.costAmount = costAmount;
        this.costTime = costTime;
        this.seatId = seatId;
        this.payStatus = payStatus; // 新增
    }

    // 部分参构造（新增记录时，ID自增、时间自动生成）
    public CostRecord(int userId, double costAmount, int seatId) {
        this.userId = userId;
        this.costAmount = costAmount;
        this.seatId = seatId;
        this.payStatus = payStatus; // 新增
    }

    // getter/setter方法
    public int getRecordId() {
        return recordId;
    }

    public void setRecordId(int recordId) {
        this.recordId = recordId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public double getCostAmount() {
        return costAmount;
    }

    public void setCostAmount(double costAmount) {
        this.costAmount = costAmount;
    }

    public Date getCostTime() {
        return costTime;
    }

    public void setCostTime(Date costTime) {
        this.costTime = costTime;
    }

    public int getSeatId() {
        return seatId;
    }

    public void setSeatId(int seatId) {
        this.seatId = seatId;
    }
    public int getPayStatus() {
        return payStatus;
    }

    public void setPayStatus(int payStatus) {
        this.payStatus = payStatus;
    }

    // toString()方法
    @Override
    public String toString() {
        return "CostRecord{" +
                "recordId=" + recordId +
                ", userId=" + userId +
                ", costAmount=" + costAmount +
                ", costTime=" + costTime +
                ", seatId=" + seatId +
                '}';
    }
}