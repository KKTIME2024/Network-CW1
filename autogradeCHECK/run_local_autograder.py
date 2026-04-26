#!/usr/bin/python3

# 本地版本的autograder，用于测试提交格式

import re
import sys
import os
import subprocess
import json


#
# 参数设置
#

# Timeout error code for the UNIX timeout command; seems to take this wierd value.
tOutCode = 31744

# Testing locally, or in Gradescope?
testLocal = True  # 改为True用于本地测试

# Full path to the submission directory.
submDir = "../cwk" if testLocal else "/autograder/submission"

# Full path to the output file.
outFile = "results.json"

# Results dictionary without the tests. Needs to be understood by Gradescope when exported as a JSON file.
result = {
    "visibility" : "visible",
    "std_visibility" : "visible",
    "output" : """LOCAL AUTOGRADER TEST - FORMAT CHECK ONLY

This autograder checks the format of your submission. 
A number of basic checks will now be performed for this submission. 
If any of the tests fail, please re-read the instructions, correct your submission accordingly, and try again.

Gradescope will nominally give one mark for each test. These marks are purely for this check.""",
    "tests" : []                        # Expand these test below.
}

# The server process.
serverProc = None

#
# 函数定义
#

# Execute command using run(), and return dictionary with code and combined stdout and stderr (if any).
def execute( cmdString, path=submDir, timeout=None ):

    # Add the timeout to the UNIX command as well as the subprocess, as the subprocess timeout seems to get ignored on Gradescope.
    shellCmd = ( "timeout {} {}".format(timeout,cmdString) if (timeout and not testLocal) else cmdString )

    # Get a completed process using the 'run' command. Any form of timeout should leave an error code of tOutCode.
    try:
        cProc = subprocess.run( [shellCmd], shell=True, cwd=path, stdout=subprocess.PIPE, stderr=subprocess.PIPE, timeout=timeout )
    except subprocess.TimeoutExpired:
        return { "code":tOutCode, "text":"Timed out after {} seconds.".format(timeout) }

    # Return with a dictionary with error code and full output as normal text.
    return { "code":cProc.returncode, "text":(cProc.stdout+cProc.stderr).decode("UTF-8") }

# Save the results to the required .json file and quit.
def saveAndQuit():

    # Make sure the server process is dead.
    try:
        if serverProc:
            serverProc.kill()
            serverProc.wait()
    except:
        pass

    # Output the .json file.
    f = open( outFile, "w" )
    f.write( json.dumps(result,indent=4) )
    f.close()

    # Print summary for local testing
    print("\n=== AUTOMATIC GRADER RESULTS ===")
    score = 0.0
    max_score = 0.0
    for test in result["tests"]:
        max_score += test["max_score"]
        score += test["score"]
        status = "PASS" if test["score"] >= test["max_score"] else "FAIL"
        print(f"\nTest: {test['number']} - {status}")
        print(f"Score: {test['score']}/{test['max_score']}")
        print(f"Output: {test['output'].split('\\n')[0]}")
    
    print(f"\nTotal Score: {score}/{max_score}")
    
    if score >= max_score:
        print("\n✅ ALL TESTS PASSED! Ready for submission.")
    else:
        print("\n❌ SOME TESTS FAILED. Please fix the issues.")
    
    # Quit.
    sys.exit(0)

# Starts from the given 'start' directory (defaults to '.') and tries to find the directory with the given file.
# If it was not found, returns 'None'. Case sensitive.
def findDirWithFile( fname, start="." ):
    for root, dirs, files in os.walk( start ):
        for file in files:
            if file == fname:
                return root

    # If still here, it was not found.
    return None



#
# 开始检查提交格式
#

print("Running local autograder...")
print("=" * 50)


#
# 1. 查找client和server目录
#

# 1(a). 尝试查找包含"Client.java"的目录
test = {
    "score" : 0.0,
    "max_score" : 1.0,
    "number" : "1. Client directory",
    "output" : "Attempting to find a directory with the file 'Client.java' (case sensitive)."
}

clientDir = findDirWithFile( "Client.java", start=submDir )

if clientDir == None:
    test["output"] += "\nCould not find client directory. Please re-submit with the required directory structure."
    result["tests"].append( test )
    saveAndQuit()
else:
    test["output"] += "\nFound the client directory: {}".format(clientDir)
    test["score"] = 1.0
    result["tests"].append( test )

# 1(b). 尝试查找包含"Server.java"的目录
test = {
    "score" : 0.0,
    "max_score" : 1.0,
    "number" : "2. Server directory",
    "output" : "Attempting to find a directory with the file 'Server.java' (case sensitive)."
}

serverDir = findDirWithFile( "Server.java", start=submDir )

if serverDir == None:
    test["output"] += "\nCould not find server directory. Please re-submit with the required directory structure."
    result["tests"].append( test )
    saveAndQuit()
else:

    # 检查server和client目录是否相同
    if serverDir == clientDir:
        test["output"] += "\nFailed. Server files appear to be on the same directory as the client files."
        result["tests"].append( test )
        saveAndQuit()

    # 如果一切正常
    test["output"] += "\nFound the server directory: {}".format(serverDir)
    test["score"] = 1.0
    result["tests"].append( test )


#
# 2. 编译所有Java代码
#

# 2(a). 编译所有client代码
test = {
    "score" : 0.0,
    "max_score" : 1.0,
    "number" : "3. Compile client code",
    "output" : "Attempting to compile all client code.\nCalling: javac *.java on {}".format(clientDir)
}

ret = execute( "javac *.java", path=clientDir )

if ret["code"] != 0:
    test["output"] += "\nFailed with code {} and message '{}'.\n".format(ret["code"],ret["text"])
    result["tests"].append( test )
    saveAndQuit()
else:
    test["output"] += "\nCompiled successfully."
    test["score"] = 1.0
    result["tests"].append( test )

# 2(b). 编译所有server代码
test = {
    "score" : 0.0,
    "max_score" : 1.0,
    "number" : "4. Compile server code",
    "output" : "Attempting to compile all server code.\nCalling: javac *.java on {}".format(serverDir)
}

ret = execute( "javac *.java", path=serverDir )

if ret["code"] != 0:
    test["output"] += "\nFailed with code {} and message '{}'.\n".format(ret["code"],ret["text"])
    result["tests"].append( test )
    saveAndQuit()
else:
    test["output"] += "\nCompiled successfully."
    test["score"] = 1.0
    result["tests"].append( test )

#
# 3. 启动服务器
#
test = {
    "score" : 0.0,
    "max_score" : 1.0,
    "number" : "5. Launch server",
    "output" : "Attempting to launch the server.\nCalling 'Java Server mouse rabbit' from {}".format(serverDir)
}

try:
    serverProc = subprocess.Popen( ["java", "Server", "mouse", "rabbit"], cwd=serverDir, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL )
except Exception as err:
    test["output"] += "\nFailed. Error was:\n".format(err)
    result["tests"].append( test )
    saveAndQuit()

# 等待服务器启动
import time
time.sleep(2)

# 如果仍然运行，则成功
if serverProc.poll() is None:
    test["output"] += "\nAppears to have been launched successfully."
    test["score"] = 1.0
else:
    test["output"] += "\nServer process terminated unexpectedly."
    result["tests"].append( test )
    saveAndQuit()

result["tests"].append( test )

#
# 4. 启动客户端
#
test = {
    "score" : 0.0,
    "max_score" : 1.0,
    "number" : "6. Launch client",
    "output" : "Attempting to launch the client while the server is still running.\nCalling 'Java Client list' from {}".format(clientDir)
}

ret = execute( "java Client list 1", path=clientDir, timeout=10 )

# 超时
if ret["code"] == tOutCode:
    test["output"] += "\nFailed - the client process timed out. Does your code expect input from the user"
    test["output"] += "\nother than command line arguments? (please read the instructions carefully)."
    result["tests"].append( test )
    saveAndQuit()

# 任何其他错误
if ret["code"] != 0:
    test["output"] += "\nFailed - process returned with code {} and message {}.".format(ret["code"],ret["text"])
    result["tests"].append( test )
    saveAndQuit()

# 如果一切正常
test["output"] += "\nClient appears to have been executed and terminated successfully."
test["score"] = 1.0
result["tests"].append( test )

#
# 5. 使用无效参数调用客户端
#
test = {
    "score" : 0.0,
    "max_score" : 1.0,
    "number" : "7. Invalid client command",
    "output" : "Calling with an invalid command; should output an error message and quit.\nCalling 'java Client wibble' from {}".format(clientDir)
}

ret = execute( "java Client wibble", path=clientDir, timeout=10 )

# 超时
if ret["code"] == tOutCode:
    test["output"] += "\nFailed - the client process timed out. This probably means your"
    test["output"] += "\nsubmission hung, rather than quit gracefully with an error message."
    result["tests"].append( test )
    saveAndQuit()

test["output"] += "\nClient appears to have exited gracefully."
test["score"] = 1.0
result["tests"].append( test )


#
# 输出最终的JSON文件
#
saveAndQuit()