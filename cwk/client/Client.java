import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Client类：列表管理系统的客户端
 * 支持三种命令：totals, list <n>, join <n> "name"
 * 通过TCP连接到本地服务器的8888端口
 */
public class Client {
    private static final String SERVER_HOST = "localhost";  // 服务器主机名
    private static final int SERVER_PORT = 8888;            // 服务器端口

    /**
     * 主方法：程序入口点
     * @param args 命令行参数：[command] [parameters...]
     */
    public static void main(String[] args) {
        // 检查是否有参数
        if (args.length == 0) {
            printUsage();
            System.exit(1);
        }
        
        String command = args[0].toLowerCase();
        
        try {
            // 根据命令类型处理
            switch (command) {
                case "totals":
                    if (args.length != 1) {
                        System.err.println("错误：totals命令不需要额外参数");
                        System.exit(1);
                    }
                    executeCommand("totals");
                    break;
                    
                case "list":
                    if (args.length != 2) {
                        System.err.println("错误：list命令需要一个列表编号参数");
                        System.err.println("用法：java Client list <listNumber>");
                        System.exit(1);
                    }
                    executeCommand("list|" + args[1]);
                    break;
                    
                case "join":
                    if (args.length < 3) {
                        System.err.println("错误：join命令需要列表编号和姓名参数");
                        System.err.println("用法：java Client join <listNumber> \"<name>\"");
                        System.exit(1);
                    }
                    String name = parseName(args, 2);
                    executeCommand("join|" + args[1] + "|" + name);
                    break;
                    
                default:
                    System.err.println("错误：未知命令 '" + command + "'");
                    printUsage();
                    System.exit(1);
            }
        } catch (NumberFormatException e) {
            System.err.println("错误：列表编号必须是有效的整数");
            System.exit(1);
        } catch (IllegalArgumentException e) {
            System.err.println("错误：" + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("错误：客户端执行失败 - " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * 执行命令并显示结果
     * @param request 请求字符串，格式为 COMMAND|param1|param2|...
     */
    private static void executeCommand(String request) {
        try (
            Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            // 设置连接超时
            socket.setSoTimeout(10000); // 10秒超时
            
            // 发送请求
            out.println(request);
            
            // 接收响应
            String response = in.readLine();
            if (response == null) {
                System.err.println("错误：服务器未返回响应");
                System.exit(1);
            }
            
            // 处理响应
            processResponse(response, request);
            
        } catch (IOException e) {
            System.err.println("错误：无法连接到服务器 - " + e.getMessage());
            System.err.println("请确保服务器正在运行在 " + SERVER_HOST + ":" + SERVER_PORT);
            System.exit(1);
        }
    }

    /**
     * 处理服务器响应
     * @param response 服务器响应字符串
     * @param request 原始请求字符串
     */
    private static void processResponse(String response, String request) {
        String[] parts = response.split("\\|", 2);
        String status = parts[0];
        
        if ("SUCCESS".equals(status)) {
            // 根据请求类型格式化输出
            String[] requestParts = request.split("\\|");
            String command = requestParts[0].toLowerCase();
            
            switch (command) {
                case "totals":
                    formatTotalsResponse(parts.length > 1 ? parts[1] : "");
                    break;
                case "list":
                    formatListResponse(parts.length > 1 ? parts[1] : "");
                    break;
                case "join":
                    System.out.println("Success.");
                    break;
                default:
                    System.out.println("成功：" + (parts.length > 1 ? parts[1] : ""));
            }
        } else if ("FAILED".equals(status)) {
            System.out.println("Failed.");
        } else if (status.startsWith("ERROR")) {
            String errorMessage = parts.length > 1 ? parts[1] : "未知错误";
            System.err.println("错误：" + errorMessage);
            System.exit(1);
        } else {
            System.err.println("错误：未知响应状态 '" + status + "'");
            System.exit(1);
        }
    }

    /**
     * 格式化totals命令的响应
     * @param responseData 响应数据部分
     */
    private static void formatTotalsResponse(String responseData) {
        String[] parts = responseData.split("\\|");
        if (parts.length < 2) {
            System.err.println("错误：totals响应格式不正确");
            System.exit(1);
        }
        
        try {
            int numLists = Integer.parseInt(parts[0]);
            int maxPerList = Integer.parseInt(parts[1]);
            
            System.out.printf("There are %d list(s), each with a maximum size of %d.%n", 
                            numLists, maxPerList);
            
            for (int i = 0; i < numLists && i + 2 < parts.length; i++) {
                int listSize = Integer.parseInt(parts[i + 2]);
                System.out.printf("List %d has %d member(s).%n", i + 1, listSize);
            }
            
        } catch (NumberFormatException e) {
            System.err.println("错误：totals响应包含无效数字");
            System.exit(1);
        }
    }

    /**
     * 格式化list命令的响应
     * @param responseData 响应数据部分
     */
    private static void formatListResponse(String responseData) {
        if (responseData.isEmpty()) {
            // 空列表 - 不输出任何内容（或空行）
            return;
        }
        
        String[] members = responseData.split("\\|");
        for (String member : members) {
            if (!member.trim().isEmpty()) {
                System.out.println(member);
            }
        }
        
        // 如果所有成员都是空字符串，也不输出任何内容
        // 这是为了处理SUCCESS|（只有状态没有成员的情况）
    }

    /**
     * 解析带引号的姓名参数
     * @param args 原始命令行参数数组
     * @param startIndex 姓名参数的起始索引
     * @return 解析后的完整姓名字符串
     */
    private static String parseName(String[] args, int startIndex) {
        StringBuilder name = new StringBuilder();
        
        for (int i = startIndex; i < args.length; i++) {
            if (i > startIndex) {
                name.append(" ");
            }
            
            // 处理引号
            String arg = args[i];
            if (arg.startsWith("\"") && arg.endsWith("\"") && arg.length() > 1) {
                // 完整的带引号字符串
                return arg.substring(1, arg.length() - 1);
            } else if (arg.startsWith("\"")) {
                // 开始引号，继续拼接直到找到结束引号
                name.append(arg.substring(1));
                for (int j = i + 1; j < args.length; j++) {
                    if (args[j].endsWith("\"")) {
                        name.append(" ").append(args[j].substring(0, args[j].length() - 1));
                        return name.toString();
                    } else {
                        name.append(" ").append(args[j]);
                    }
                }
                throw new IllegalArgumentException("姓名参数缺少结束引号");
            } else {
                // 没有引号的简单姓名
                name.append(arg);
            }
        }
        
        return name.toString();
    }

    /**
     * 打印使用说明
     */
    private static void printUsage() {
        System.out.println("列表管理系统客户端");
        System.out.println("用法：");
        System.out.println("  java Client totals                         - 显示所有列表统计信息");
        System.out.println("  java Client list <listNumber>              - 显示指定列表的成员");
        System.out.println("  java Client join <listNumber> \"<name>\"    - 添加成员到指定列表");
        System.out.println();
        System.out.println("示例：");
        System.out.println("  java Client totals");
        System.out.println("  java Client list 1");
        System.out.println("  java Client join 1 \"William Haydon\"");
        System.out.println("  java Client join 1 \"John Doe\"");
    }
}