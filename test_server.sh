#!/bin/bash

echo "=== 测试服务器和客户端功能 ==="
echo ""

# 清理之前可能存在的日志文件
cd cwk/server
rm -f log.txt
cd ../..

echo "1. 启动服务器（3个列表，每个最多2个成员）"
cd cwk/server
java Server 3 2 &
SERVER_PID=$!
echo "服务器启动，PID: $SERVER_PID"

# 等待服务器启动
sleep 3
echo ""

echo "2. 测试客户端命令"
echo ""

cd ../client

echo "2.1 测试 totals 命令"
java Client totals
echo ""

echo "2.2 测试 join 命令"
java Client join 1 "William Haydon"
java Client join 1 "Constance Sachs"
java Client join 3 "Gerald Westerby"
echo ""

echo "2.3 测试 list 命令"
java Client list 1
echo ""

echo "2.4 测试 list 命令（列表为空）"
java Client list 2
echo ""

echo "2.5 测试 totals 命令（更新后）"
java Client totals
echo ""

echo "2.6 测试失败的 join 命令（列表已满）"
java Client join 1 "Percival Alleline"
echo ""

echo "2.7 测试无效的列表编号"
java Client list 5
echo ""

echo "3. 检查日志文件"
cd ../server
echo ""
echo "日志文件内容（log.txt）："
echo "======================="
cat log.txt
echo "======================="

echo ""
echo "4. 停止服务器"
kill $SERVER_PID
wait $SERVER_PID 2>/dev/null

echo ""
echo "=== 测试完成 ==="