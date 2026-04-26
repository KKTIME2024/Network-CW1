#!/bin/bash

echo "=== 全面功能测试 ==="
echo ""

# 清理
rm -f cwk/server/log.txt

echo "1. 启动服务器（5个列表，每个最多3个成员）"
cd cwk/server
java Server 5 3 &
SERVER_PID=$!
echo "服务器PID: $SERVER_PID"
sleep 3
cd ../..

echo ""
echo "2. 测试各种客户端命令"
echo ""

cd cwk/client

echo "2.1 初始状态"
java Client totals
echo ""

echo "2.2 添加成员到不同列表"
java Client join 1 "Alice Johnson"
java Client join 1 "Bob Smith"
java Client join 1 "Charlie Brown"
java Client join 2 "David Wilson"
java Client join 3 "Eva Davis"
java Client join 5 "Frank Miller"
echo ""

echo "2.3 测试列表已满的情况"
java Client join 1 "Grace Lee"
echo ""

echo "2.4 查看各个列表"
echo "列表1："
java Client list 1
echo ""
echo "列表2："
java Client list 2
echo ""
echo "列表3："
java Client list 3
echo ""
echo "列表4（空）："
java Client list 4
echo ""
echo "列表5："
java Client list 5
echo ""

echo "2.5 更新后的统计信息"
java Client totals
echo ""

echo "2.6 测试带空格的姓名"
java Client join 2 "\"John Michael Doe\""
java Client join 3 "\"Anna Maria Garcia\""
echo ""

echo "2.7 验证更新"
java Client list 2
echo ""
java Client list 3
echo ""

echo "2.8 错误情况测试"
echo "无效命令："
java Client invalidcommand
echo ""
echo "缺少参数："
java Client list
echo ""
echo "无效列表编号："
java Client list 10
echo ""
echo "无效列表编号（负数）："
java Client list -1
echo ""
echo "join缺少参数："
java Client join
echo ""
echo "join缺少姓名："
java Client join 1
echo ""

echo "3. 并发测试（快速连续执行多个命令）"
echo "这是一个基本并发测试..."
for i in {1..5}; do
    java Client totals > /dev/null 2>&1 &
done
wait
echo "并发测试完成"
echo ""

echo "4. 检查日志文件"
cd ../server
echo ""
echo "日志文件行数："
wc -l log.txt
echo ""
echo "日志文件最后10行："
tail -10 log.txt
echo ""

echo "5. 停止服务器"
kill $SERVER_PID
wait $SERVER_PID 2>/dev/null

echo ""
echo "6. 测试错误参数启动服务器"
echo ""
echo "6.1 测试无参数："
java Server
echo ""
echo "6.2 测试一个参数："
java Server 5
echo ""
echo "6.3 测试无效参数（字符串）："
java Server five three
echo ""
echo "6.4 测试无效参数（零）："
java Server 0 0
echo ""
echo "6.5 测试负参数："
java Server -1 -2
echo ""

echo "7. 清理测试文件"
cd ../..
rm -f cwk/server/log.txt
rm -f cwk/server/*.class cwk/client/*.class
rm -f cwk/server/Logger\$*.class cwk/server/ClientHandler\$*.class 2>/dev/null

echo ""
echo "=== 全面测试完成 ==="