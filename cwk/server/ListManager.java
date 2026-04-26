import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ListManager类：管理所有的列表和成员数据
 * 提供线程安全的列表操作，包括添加成员、获取列表信息和统计信息
 */
public class ListManager {
    private final int numLists;              // 列表数量
    private final int maxPerList;            // 每个列表的最大成员数
    private final List<List<String>> lists;  // 存储所有列表的成员

    /**
     * 构造函数：初始化列表管理器
     * @param numLists 列表数量
     * @param maxPerList 每个列表的最大成员数
     * @throws IllegalArgumentException 如果参数无效
     */
    public ListManager(int numLists, int maxPerList) {
        if (numLists <= 0 || maxPerList <= 0) {
            throw new IllegalArgumentException("列表数量和最大成员数必须大于0");
        }
        
        this.numLists = numLists;
        this.maxPerList = maxPerList;
        
        // 创建线程安全的列表集合
        lists = Collections.synchronizedList(new ArrayList<>(numLists));
        
        // 初始化所有列表
        for (int i = 0; i < numLists; i++) {
            lists.add(Collections.synchronizedList(new ArrayList<>(maxPerList)));
        }
    }

    /**
     * 获取列表数量
     * @return 列表数量
     */
    public int getNumLists() {
        return numLists;
    }

    /**
     * 获取每个列表的最大成员数
     * @return 最大成员数
     */
    public int getMaxPerList() {
        return maxPerList;
    }

    /**
     * 获取指定列表的当前成员数
     * @param listIndex 列表索引（从1开始）
     * @return 成员数量
     * @throws IllegalArgumentException 如果列表索引无效
     */
    public int getListSize(int listIndex) {
        validateListIndex(listIndex);
        return lists.get(listIndex - 1).size();
    }

    /**
     * 获取所有列表的成员统计信息
     * @return 包含所有列表成员数的数组
     */
    public int[] getAllListSizes() {
        int[] sizes = new int[numLists];
        for (int i = 0; i < numLists; i++) {
            sizes[i] = lists.get(i).size();
        }
        return sizes;
    }

    /**
     * 获取指定列表的所有成员
     * @param listIndex 列表索引（从1开始）
     * @return 成员列表
     * @throws IllegalArgumentException 如果列表索引无效
     */
    public List<String> getListMembers(int listIndex) {
        validateListIndex(listIndex);
        List<String> members = lists.get(listIndex - 1);
        // 返回副本以避免并发修改
        synchronized (members) {
            return new ArrayList<>(members);
        }
    }

    /**
     * 尝试将成员添加到指定列表
     * @param listIndex 列表索引（从1开始）
     * @param memberName 成员姓名
     * @return true 如果添加成功，false 如果列表已满
     * @throws IllegalArgumentException 如果列表索引无效或姓名为空
     */
    public boolean addMember(int listIndex, String memberName) {
        validateListIndex(listIndex);
        if (memberName == null || memberName.trim().isEmpty()) {
            throw new IllegalArgumentException("成员姓名不能为空");
        }
        
        List<String> targetList = lists.get(listIndex - 1);
        synchronized (targetList) {
            if (targetList.size() >= maxPerList) {
                return false; // 列表已满
            }
            targetList.add(memberName.trim());
            return true;
        }
    }

    /**
     * 验证列表索引的有效性
     * @param listIndex 要验证的列表索引
     * @throws IllegalArgumentException 如果索引无效
     */
    private void validateListIndex(int listIndex) {
        if (listIndex < 1 || listIndex > numLists) {
            throw new IllegalArgumentException(
                String.format("列表索引必须在1到%d之间（实际值：%d）", numLists, listIndex)
            );
        }
    }

    /**
     * 获取系统状态摘要
     * @return 包含列表数量、最大成员数和各列表成员数的字符串
     */
    public String getSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("列表数量：%d，每个列表最大成员数：%d\n", numLists, maxPerList));
        
        int[] sizes = getAllListSizes();
        for (int i = 0; i < sizes.length; i++) {
            sb.append(String.format("列表 %d：%d 个成员\n", i + 1, sizes[i]));
        }
        
        return sb.toString();
    }

    /**
     * 重置所有列表（清空所有成员）
     * 主要用于测试
     */
    public void resetAllLists() {
        for (List<String> list : lists) {
            synchronized (list) {
                list.clear();
            }
        }
    }
}