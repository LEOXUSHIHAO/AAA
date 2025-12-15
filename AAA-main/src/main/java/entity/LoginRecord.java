package entity;

import java.util.Date;

/**
 * 登录记录实体类：对应数据库login_record表
 */
public class LoginRecord {
    // 属性
    private int recordId;       // 记录ID（主键）
    private int userId;         // 关联用户ID
    private Date loginTime;     // 登录时间
    private Date logoutTime;    // 登出时间
    private int seatId;         // 关联座位ID

    // 无参构造
    public LoginRecord() {
    }

    // 全参构造
    public LoginRecord(int recordId, int userId, Date loginTime, Date logoutTime, int seatId) {
        this.recordId = recordId;
        this.userId = userId;
        this.loginTime = loginTime;
        this.logoutTime = logoutTime;
        this.seatId = seatId;
    }

    // 部分参构造（新增登录记录时，ID自增、登录时间自动生成、登出时间为null）
    public LoginRecord(int userId, int seatId) {
        this.userId = userId;
        this.seatId = seatId;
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

    public Date getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(Date loginTime) {
        this.loginTime = loginTime;
    }

    public Date getLogoutTime() {
        return logoutTime;
    }

    public void setLogoutTime(Date logoutTime) {
        this.logoutTime = logoutTime;
    }

    public int getSeatId() {
        return seatId;
    }

    public void setSeatId(int seatId) {
        this.seatId = seatId;
    }

    // toString()方法
    @Override
    public String toString() {
        return "LoginRecord{" +
                "recordId=" + recordId +
                ", userId=" + userId +
                ", loginTime=" + loginTime +
                ", logoutTime=" + logoutTime +
                ", seatId=" + seatId +
                '}';
    }
}