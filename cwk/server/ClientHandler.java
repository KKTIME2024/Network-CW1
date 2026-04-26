import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ClientHandler类：处理单个客户端连接
 * 每个客户端连接都会创建独立的ClientHandler实例
 * 实现请求解析、命令执行和响应发送功能
 */
public class ClientHandler implements Runnable {
    private final Socket clientSocket;        // 客户端套接字
    private final ListManager listManager;    // 共享的列表管理器
    private final Logger logger;              // 日志记录器
    private final String clientIp;            // 客户端IP地址

    /**
     * 构造函数
     * @param clientSocket 客户端套接字
     * @param listManager 列表管理器
     * @param logger 日志记录器
     */
    public ClientHandler(Socket clientSocket, ListManager listManager, Logger logger) {
        this.clientSocket = clientSocket;
        this.listManager = listManager;
        this.logger = logger;
        this.clientIp = clientSocket.getInetAddress().getHostAddress();
    }

    /**
     * 线程执行入口点
     */
    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)
        ) {
            // 读取客户端请求
            String requestLine = in.readLine();
            if (requestLine == null) {
                logger.logError(clientIp, "Received empty request");
                return;
            }

            // 记录请求到日志
            logger.logRequest(clientIp, requestLine);

            // 解析和执行请求
            String response = processRequest(requestLine);
            
            // 发送响应给客户端
            out.println(response);

        } catch (IOException e) {
            logger.logError(clientIp, "I/O error: " + e.getMessage());
        } catch (Exception e) {
            logger.logError(clientIp, "Unexpected error: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                logger.logError(clientIp, "Error closing socket: " + e.getMessage());
            }
        }
    }

    /**
     * 处理客户端请求
     * @param requestLine 原始请求字符串
     * @return 响应字符串
     */
    private String processRequest(String requestLine) {
        // 解析请求参数
        String[] parts = parseRequest(requestLine);
        if (parts.length == 0) {
            return "ERROR|Invalid request format";
        }

        String command = parts[0].toLowerCase();
        
        try {
            switch (command) {
                case "totals":
                    return handleTotalsCommand();
                case "list":
                    if (parts.length < 2) {
                        return "ERROR|Missing list index for list command";
                    }
                    int listIndex = Integer.parseInt(parts[1]);
                    return handleListCommand(listIndex);
                case "join":
                    if (parts.length < 3) {
                        return "ERROR|Missing parameters for join command";
                    }
                    int joinIndex = Integer.parseInt(parts[1]);
                    String memberName = parts[2];
                    return handleJoinCommand(joinIndex, memberName);
                default:
                    return "ERROR|Unknown command: " + command;
            }
        } catch (NumberFormatException e) {
            return "ERROR|Invalid number format";
        } catch (IllegalArgumentException e) {
            return "ERROR|" + e.getMessage();
        } catch (Exception e) {
            return "ERROR|Server error: " + e.getMessage();
        }
    }

    /**
     * 解析请求字符串
     * @param requestLine 请求字符串，格式：COMMAND|param1|param2|...
     * @return 解析后的参数数组
     */
    private String[] parseRequest(String requestLine) {
        if (requestLine == null || requestLine.trim().isEmpty()) {
            return new String[0];
        }
        return requestLine.split("\\|", -1); // 保留空字符串
    }

    /**
     * 处理totals命令：返回列表统计信息
     * @return 格式：SUCCESS|numLists|maxPerList|size1|size2|...
     */
    private String handleTotalsCommand() {
        StringBuilder response = new StringBuilder("SUCCESS");
        response.append("|").append(listManager.getNumLists());
        response.append("|").append(listManager.getMaxPerList());
        
        int[] sizes = listManager.getAllListSizes();
        for (int size : sizes) {
            response.append("|").append(size);
        }
        
        return response.toString();
    }

    /**
     * 处理list命令：返回指定列表的所有成员
     * @param listIndex 列表索引（从1开始）
     * @return 格式：SUCCESS|member1|member2|... 或 SUCCESS| (如果列表为空)
     */
    private String handleListCommand(int listIndex) {
        listManager.getListSize(listIndex); // 验证索引有效性
        
        StringBuilder response = new StringBuilder("SUCCESS");
        for (String member : listManager.getListMembers(listIndex)) {
            response.append("|").append(member);
        }
        
        return response.toString();
    }

    /**
     * 处理join命令：尝试添加成员到列表
     * @param listIndex 列表索引（从1开始）
     * @param memberName 成员姓名
     * @return SUCCESS 或 FAILED
     */
    private String handleJoinCommand(int listIndex, String memberName) {
        boolean success = listManager.addMember(listIndex, memberName);
        return success ? "SUCCESS" : "FAILED";
    }

    /**
     * 获取客户端IP地址
     * @return 客户端IP地址
     */
    public String getClientIp() {
        return clientIp;
    }
}