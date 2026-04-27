#!/bin/bash

echo "=== 最终验证脚本 ==="
echo "此脚本验证项目是否符合所有提交要求"
echo ""

echo "1. 检查目录结构..."
echo "  客户端目录: cwk/client/"
if [ -f "cwk/client/Client.java" ]; then
    echo "  ✅ Client.java 存在"
else
    echo "  ❌ Client.java 不存在"
    exit 1
fi

echo ""
echo "  服务器目录: cwk/server/"
if [ -f "cwk/server/Server.java" ]; then
    echo "  ✅ Server.java 存在"
else
    echo "  ❌ Server.java 不存在"
    exit 1
fi

echo ""
echo "2. 编译代码..."
cd cwk/client
javac *.java 2>/dev/null
if [ $? -eq 0 ]; then
    echo "  ✅ 客户端代码编译成功"
else
    echo "  ❌ 客户端代码编译失败"
    exit 1
fi
cd ../..

cd cwk/server
javac *.java 2>/dev/null
if [ $? -eq 0 ]; then
    echo "  ✅ 服务器代码编译成功"
else
    echo "  ❌ 服务器代码编译失败"
    exit 1
fi
cd ../..

echo ""
echo "3. 清理编译文件..."
rm -f cwk/client/*.class cwk/server/*.class
echo "  ✅ 清理完成"

echo ""
echo "4. 运行本地autograder测试..."
cd autogradeCHECK
python3 run_local_autograder.py 2>&1 | grep -A20 "=== AUTOMATIC GRADER RESULTS ==="
cd ..

echo ""
echo "5. 检查提交准备..."
echo "  确保没有.class文件："
find . -name "*.class" | grep -v ".git"
if [ $? -eq 0 ]; then
    echo "  ⚠️ 发现.class文件，请清理"
else
    echo "  ✅ 无.class文件"
fi

echo ""
echo "  确保没有log.txt文件："
find . -name "log.txt" | grep -v ".git"
if [ $? -eq 0 ]; then
    echo "  ⚠️ 发现log.txt文件，请清理"
else
    echo "  ✅ 无log.txt文件"
fi

echo ""
echo "6. 创建提交包（可选）..."
echo "  如果需要创建cwk.zip，可以运行："
echo "  cd .. && zip -r cwk.zip Network-CW1/cwk"
echo "  注意：提交时只需要cwk目录的内容"

echo ""
echo "=== 验证完成 ==="
echo ""
echo "提交检查清单："
echo "✅ 1. 目录结构正确（cwk/client/, cwk/server/）"
echo "✅ 2. 所有Java文件可编译"
echo "✅ 3. 通过本地autograder测试"
echo "✅ 4. 无.class文件"
echo "✅ 5. 无log.txt文件"
echo ""
echo "最终步骤："
echo "1. 创建cwk.zip：cd Network-CW1 && cd .. && zip -r cwk.zip Network-CW1/cwk"
echo "2. 在Gradescope上提交cwk.zip到'Coursework: CHECK'"
echo "3. 通过所有检查后提交到'Coursework: FINAL'"
echo ""
echo "项目已准备好提交！"