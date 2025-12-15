package util;

import java.math.BigDecimal;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * 计费工具类：封装时长计算、费用计算的通用方法
 */
public class BillCalculateUtil {
    /**
     * 计算两个时间的时长（小时，保留2位小数）
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 时长（小时）
     */
    public static BigDecimal calculateHours(Date startTime, Date endTime) {
        if (startTime == null || endTime == null) {
            return BigDecimal.ZERO;
        }
        long minutes = TimeUnit.MILLISECONDS.toMinutes(endTime.getTime() - startTime.getTime());
        return new BigDecimal(minutes).divide(new BigDecimal(60), 2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * 计算总费用
     * @param hours 时长（小时）
     * @param hourlyRate 每小时费率
     * @return 总费用
     */
    public static BigDecimal calculateTotalCost(BigDecimal hours, BigDecimal hourlyRate) {
        if (hours.compareTo(BigDecimal.ZERO) <= 0 || hourlyRate.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return hours.multiply(hourlyRate).setScale(2, BigDecimal.ROUND_HALF_UP);
    }
}