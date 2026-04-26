import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Logger类：负责记录服务器活动日志
 * 按照要求格式记录客户端请求：date|time|client IP address|request
 */
public class Logger {
    private final PrintWriter logWriter;  // 日志文件写入器
    private final SimpleDateFormat dateFormat;  // 日期时间格式化器

    /**
     * 构造函数：创建日志文件
     * @param filePath 日志文件路径
     * @throws IOException 如果无法创建或写入日志文件
     */
    public Logger(String filePath) throws IOException {
        // 创建新的日志文件（覆盖现有文件）
        logWriter = new PrintWriter(new FileWriter(filePath, false));
        dateFormat = new SimpleDateFormat("yyyy-MM-dd|HH:mm:ss");
        
        // 不需要写头部行，只记录请求
    }

    /**
     * 记录客户端请求
     * @param clientIp 客户端IP地址
     * @param request 客户端请求内容
     */
    public synchronized void logRequest(String clientIp, String request) {
        String timestamp = dateFormat.format(new Date());
        String logEntry = String.format("%s|%s|%s", timestamp, clientIp, request);
        
        logWriter.println(logEntry);
        logWriter.flush(); // 立即写入，确保数据不会丢失
    }

    /**
     * 记录错误信息（仅用于内部调试，不写入标准日志文件）
     * @param clientIp 客户端IP地址
     * @param error 错误信息
     */
    public synchronized void logError(String clientIp, String error) {
        String timestamp = dateFormat.format(new Date());
        System.err.printf("[ERROR %s] %s: %s%n", timestamp, clientIp, error);
    }

    /**
     * 记录服务器启动信息
     * @param numLists 列表数量
     * @param maxPerList 每个列表的最大成员数
     */
    public synchronized void logServerStart(int numLists, int maxPerList) {
        String timestamp = dateFormat.format(new Date());
        System.out.printf("[INFO %s] Server started with %d lists, max %d per list%n", 
                          timestamp, numLists, maxPerList);
    }

    /**
     * 记录服务器关闭信息
     */
    public synchronized void logServerShutdown() {
        String timestamp = dateFormat.format(new Date());
        System.out.printf("[INFO %s] Server shutting down%n", timestamp);
    }

    /**
     * 记录新客户端连接
     * @param clientIp 客户端IP地址
     */
    public synchronized void logClientConnection(String clientIp) {
        String timestamp = dateFormat.format(new Date());
        System.out.printf("[INFO %s] New client connected: %s%n", timestamp, clientIp);
    }

    /**
     * 关闭日志文件
     */
    public synchronized void close() {
        if (logWriter != null) {
            logWriter.flush();
            logWriter.close();
        }
    }

    /**
     * 检查日志文件是否可写
     * @return true如果日志写入器打开且未关闭
     */
    public boolean isOpen() {
        return logWriter != null && !logWriter.checkError();
    }
}