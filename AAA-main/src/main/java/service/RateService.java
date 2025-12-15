package service;

import dao.RateDao;
import dao.RateDaoImpl;
import entity.Rate;
import entity.User;

import java.util.List;

/**
 * 费率服务：处理费率的查询、新增、更新等逻辑
 */
public class RateService {
    private RateDao rateDao = new RateDaoImpl();

    /**
     * 根据费率ID查询费率信息
     * @param rateId 费率ID
     * @param currentUser 当前登录用户
     * @return 费率对象
     */
    public Rate getRateById(int rateId, User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        return rateDao.findById(rateId, currentUser);
    }

    /**
     * 根据座位类型查询费率（核心：用于计算消费金额）
     * @param seatType 座位类型
     * @param currentUser 当前登录用户
     * @return 费率对象
     */
    public Rate getRateBySeatType(int seatType, User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        return rateDao.findBySeatType(seatType, currentUser);
    }

    /**
     * 新增费率（仅管理员可操作）
     * @param rate 费率对象
     * @param currentUser 当前登录用户（管理员）
     * @return 新增成功返回true，失败返回false
     */
    public boolean addRate(Rate rate, User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        if (currentUser.getUserType() != 1) {
            System.err.println("无权限：仅管理员可新增费率");
            return false;
        }
        int rows = rateDao.addRate(rate, currentUser);
        return rows > 0;
    }

    /**
     * 更新费率（仅管理员可操作）
     * @param rate 费率对象
     * @param currentUser 当前登录用户（管理员）
     * @return 更新成功返回true，失败返回false
     */
    public boolean updateRate(Rate rate, User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        if (currentUser.getUserType() != 1) {
            System.err.println("无权限：仅管理员可更新费率");
            return false;
        }
        int rows = rateDao.updateRate(rate, currentUser);
        return rows > 0;
    }

    /**
     * 查询所有费率
     * @param currentUser 当前登录用户
     * @return 费率列表
     */
    public List<Rate> getAllRates(User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        return rateDao.findAll(currentUser);
    }
}