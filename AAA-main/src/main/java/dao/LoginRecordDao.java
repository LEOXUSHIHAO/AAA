package dao;

import entity.LoginRecord;
import entity.User;
import java.util.List;

/**
 * 登录记录DAO接口
 */
public interface LoginRecordDao {
    /**
     * 根据记录ID查询登录记录
     * @param recordId 记录ID
     * @param currentUser 当前登录用户
     * @return 登录记录对象
     */
    LoginRecord findById(int recordId, User currentUser);

    /**
     * 根据用户ID查询登录记录
     * @param userId 用户ID
     * @param currentUser 当前登录用户
     * @return 登录记录列表
     */
    List<LoginRecord> findByUserId(int userId, User currentUser);

    /**
     * 添加登录记录（用户登录时）
     * @param record 登录记录对象
     * @param currentUser 当前登录用户
     * @return 受影响的行数
     */
    int addLoginRecord(LoginRecord record, User currentUser);

    /**
     * 更新登出时间（用户登出时）
     * @param recordId 记录ID
     * @param logoutTime 登出时间
     * @param currentUser 当前登录用户
     * @return 受影响的行数
     */
    int updateLogoutTime(int recordId, java.util.Date logoutTime, User currentUser);

    /**
     * 查询所有登录记录（管理员权限）
     * @param currentUser 当前登录用户
     * @return 登录记录列表
     */
    List<LoginRecord> findAll(User currentUser);
}