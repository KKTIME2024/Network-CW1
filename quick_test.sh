#!/bin/bash

echo "=== 快速功能验证测试 ==="
echo ""

# 清理
rm -f cwk/server/log.txt

echo "1. 按照课程示例启动服务器（3个列表，每个最多2个成员）"
cd cwk/server
java Server 3 2 &
SERVER_PID=$!
echo "服务器PID: $SERVER_PID"
sleep 3
cd ../..

echo ""
echo "2. 按照课程示例测试所有命令"
echo ""

cd cwk/client

echo "2.1 测试 totals 命令（初始状态）"
java Client totals
echo ""

echo "2.2 测试 join 命令"
java Client join 1 "\"William Haydon\""
java Client join 1 "\"Constance Sachs\""
java Client join 3 "\"Gerald Westerby\""
echo ""

echo "2.3 测试 join 命令（列表已满）"
java Client join 1 "\"Percival Alleline\""
echo ""

echo "2.4 测试 list 命令"
java Client list 1
echo ""

echo "2.5 测试 totals 命令（更新后）"
java Client totals
echo ""

echo "3. 检查日志文件"
cd ../server
echo ""
echo "日志文件内容："
echo "======================="
cat log.txt
echo "======================="
echo ""

echo "4. 停止服务器"
kill $SERVER_PID
wait $SERVER_PID 2>/dev/null

echo ""
echo "5. 验证格式检查"
cd ../../autogradeCHECK
echo "运行本地autograder..."
python3 run_local_autograder.py

echo ""
echo "=== 测试完成 ==="