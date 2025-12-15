package service;

import util.DBBackupRestoreUtil;

public class BackupRestoreService {
    // 原有SQL命令备份
    public String doSQLBackup(String fileName) {
        return DBBackupRestoreUtil.backupBySQL(fileName);
    }

    // 原有SQL命令恢复
    public String doSQLRestore(String fileName) {
        return DBBackupRestoreUtil.restoreBySQL(fileName);
    }

    // 新增：客户端工具备份（支持额外参数）
    public String doClientBackup(String fileName, String extraParams) {
        return DBBackupRestoreUtil.backupByClient(fileName, extraParams);
    }

    // 新增：设置客户端工具路径（如用户自定义了工具位置）
    public void setClientPaths(String mysqldumpPath, String mysqlPath) {
        DBBackupRestoreUtil.setMysqldumpPath(mysqldumpPath);
        DBBackupRestoreUtil.setMysqlClientPath(mysqlPath);
    }
}