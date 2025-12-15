package util;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DBBackupRestoreUtil {
    // 原有数据库配置...
    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "3306";
    private static final String DB_NAME = "internet_cafe_system";
    private static final String DB_USER = "root";
    private static final String DB_PWD = "123456";
    private static final String BACKUP_PATH = System.getProperty("user.dir") + "/backup/";

    // 新增：客户端工具路径配置（支持自定义，默认自动查找系统路径）
    private static String MYSQLDUMP_PATH = "D:/MySQL/MySQL Workbench 8.0/mysqldump.exe";
    private static String MYSQL_CLIENT_PATH = "D:/MySQL/MySQL Server 8.0/bin/mysql.exe";

    // 提供客户端工具路径设置方法（允许外部指定工具位置）
    public static void setMysqldumpPath(String path) {
        MYSQLDUMP_PATH = path;
    }

    public static void setMysqlClientPath(String path) {
        MYSQL_CLIENT_PATH = path;
    }

    // 原有backupBySQL方法修改：使用配置的客户端工具路径
    public static String backupBySQL(String fileName) {
        // 确保备份目录存在
        java.io.File backupDir = new java.io.File(BACKUP_PATH);
        if (!backupDir.exists()) {
            backupDir.mkdirs();
        }
        String backupFile = BACKUP_PATH + fileName;

        // 构建命令：使用配置的MYSQLDUMP_PATH
        String os = System.getProperty("os.name").toLowerCase();
        ProcessBuilder pb;
        if (os.contains("win")) {
            pb = new ProcessBuilder(
                    "cmd", "/c",
                    MYSQLDUMP_PATH, "-h" + DB_HOST, "-P" + DB_PORT, "-u" + DB_USER, "-p" + DB_PWD,
                    DB_NAME, ">", backupFile
            );
        } else {
            pb = new ProcessBuilder(
                    "bash", "-c",
                    MYSQLDUMP_PATH + " -h" + DB_HOST + " -P" + DB_PORT + " -u" + DB_USER + " -p" + DB_PWD +
                            " " + DB_NAME + " > " + backupFile
            );
        }

        // 原有执行逻辑...
        try {
            Process process = pb.start();
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                return "无参数备份成功！备份文件路径：" + backupFile;
            } else {
                return "无参数备份失败！退出码：" + exitCode + "，请检查客户端工具路径是否正确";
            }
        } catch (IOException | InterruptedException e) {
            return "无参数备份异常：" + e.getMessage();
        }
    }

    public static String restoreBySQL(String fileName) {
        String backupFile = BACKUP_PATH + fileName;
        java.io.File file = new java.io.File(backupFile);
        if (!file.exists()) {
            return "备份文件不存在！路径：" + backupFile;
        }

        // 处理备份文件路径中的空格（添加双引号）
        String quotedBackupFile = "\"" + backupFile + "\"";
        // 处理mysql客户端路径中的空格（添加双引号）
        String quotedMysqlPath = "\"" + MYSQL_CLIENT_PATH + "\"";

        String os = System.getProperty("os.name").toLowerCase();
        ProcessBuilder pb;
        if (os.contains("win")) {
            // 关键：给整个命令加外层双引号，确保CMD解析带空格的路径
            String fullCommand = "\"" + quotedMysqlPath + " -h" + DB_HOST + " -P" + DB_PORT +
                    " -u" + DB_USER + " -p" + DB_PWD + " " + DB_NAME +
                    " < " + quotedBackupFile + "\"";
            pb = new ProcessBuilder("cmd", "/c", fullCommand);
        }else {
            // Linux/Mac：保持原逻辑（bash能正确解析重定向）
            pb = new ProcessBuilder(
                    "bash", "-c",
                    MYSQL_CLIENT_PATH + " -h" + DB_HOST + " -P" + DB_PORT +
                            " -u" + DB_USER + " -p" + DB_PWD + " " + DB_NAME +
                            " < " + backupFile
            );
        }

        try {
            Process process = pb.start();
            // 读取错误流（关键：捕获mysql执行时的具体错误信息）

            int exitCode = process.waitFor();
            if (exitCode == 0) {
                return "备份恢复成功！";
            } else {
                // 输出错误信息，便于排查
                return "备份恢复失败！退出码：" + exitCode ;
            }
        } catch (IOException | InterruptedException e) {
            return "备份恢复异常：" + e.getMessage();
        }
    }

    public static String backupByClient(String fileName, String extraParams) {
        String backupFile = BACKUP_PATH + fileName;
        java.io.File backupDir = new java.io.File(BACKUP_PATH);
        if (!backupDir.exists()) {
            backupDir.mkdirs();
        }

        String os = System.getProperty("os.name").toLowerCase();
        ProcessBuilder pb;

        // 拆分额外参数为数组（处理多个参数的情况，如"--no-data --tables user"）
        String[] extraParamsArray = extraParams.split("\\s+"); // 按空格分割参数

        if (os.contains("win")) {
            // 构建参数列表：cmd /c mysqldump.exe -h... [额外参数] 数据库名 > 备份文件
            List<String> commandList = new ArrayList<>();
            commandList.add("cmd");
            commandList.add("/c");
            commandList.add(MYSQLDUMP_PATH); // 路径作为单独参数，ProcessBuilder会处理空格
            commandList.add("-h" + DB_HOST);
            commandList.add("-P" + DB_PORT);
            commandList.add("-u" + DB_USER);
            commandList.add("-p" + DB_PWD);
            // 添加额外参数（如--no-data）
            Collections.addAll(commandList, extraParamsArray);
            commandList.add(DB_NAME);
            commandList.add(">");
            commandList.add(backupFile);

            pb = new ProcessBuilder(commandList);
        } else {
            // Linux/Mac处理方式类似，使用参数列表
            List<String> commandList = new ArrayList<>();
            commandList.add("bash");
            commandList.add("-c");
            commandList.add(MYSQLDUMP_PATH);
            commandList.add("-h" + DB_HOST);
            commandList.add("-P" + DB_PORT);
            commandList.add("-u" + DB_USER);
            commandList.add("-p" + DB_PWD);
            Collections.addAll(commandList, extraParamsArray);
            commandList.add(DB_NAME);
            commandList.add(">");
            commandList.add(backupFile);

            pb = new ProcessBuilder(commandList);
        }

        try {
            Process process = pb.start();
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                return "有参备份成功！备份文件路径：" + backupFile + "，使用参数：" + extraParams;
            } else {
                return "有参备份备份失败！退出码：" + exitCode;
            }
        } catch (IOException | InterruptedException e) {
            return "有参备份备份异常：" + e.getMessage();
        }
    }
}