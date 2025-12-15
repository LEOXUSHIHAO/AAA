package dao;

import entity.CostRecord;
import entity.User;
import java.util.List;

/**
 * 消费记录DAO接口
 */
public interface CostRecordDao {
    /**
     * 根据记录ID查询消费记录
     * @param recordId 记录ID
     * @param currentUser 当前登录用户（用于获取权限连接）
     * @return 消费记录对象
     */
    CostRecord findById(int recordId, User currentUser);

    /**
     * 根据用户ID查询消费记录
     * @param userId 用户ID
     * @param currentUser 当前登录用户
     * @return 消费记录列表
     */
    List<CostRecord> findByUserId(int userId, User currentUser);

    /**
     * 新增消费记录
     * @param record 消费记录对象
     * @param currentUser 当前登录用户
     * @return 受影响的行数
     */
    int addCostRecord(CostRecord record, User currentUser);

    /**
     * 查询所有消费记录
     * @param currentUser 当前登录用户
     * @return 消费记录列表
     */
    List<CostRecord> findAll(User currentUser);
    int findMaxRecordId(User currentUser);
}