package entity;
/**
 * 费率实体类：对应数据库rate表（已移除rateType属性）
 */
public class Rate {
    private int rateId;         // 费率ID（主键）
    private double hourlyRate;  // 小时费率
    private String seatType;    // 座位类型（VARCHAR，与数据库匹配）
    // 可选：添加updateTime字段（如果需要操作更新时间）
    // private Date updateTime;

    // 无参构造
    public Rate() {
    }

    // 全参构造（不含rateType）
    public Rate(int rateId, double hourlyRate, String seatType) {
        this.rateId = rateId;
        this.hourlyRate = hourlyRate;
        this.seatType = seatType;
    }

    // 新增费率时的构造（ID自增）
    public Rate(double hourlyRate, String seatType) {
        this.hourlyRate = hourlyRate;
        this.seatType = seatType;
    }

    // getter/setter（仅保留现有属性）
    public int getRateId() {
        return rateId;
    }

    public void setRateId(int rateId) {
        this.rateId = rateId;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public String getSeatType() {
        return seatType;
    }

    public void setSeatType(String seatType) {
        this.seatType = seatType;
    }

    // toString()
    @Override
    public String toString() {
        return "Rate{" +
                "rateId=" + rateId +
                ", hourlyRate=" + hourlyRate +
                ", seatType='" + seatType + '\'' +
                '}';
    }
}