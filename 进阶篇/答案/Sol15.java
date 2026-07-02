/**
 * 答案与详细讲解：集合框架 - Set
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.util.*;

public class Sol15 {

    // 自定义对象（练习2）
    static class Person2 {
        String name;
        int age;

        Person2(String name, int age) { this.name = name; this.age = age; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;                              // 同一对象
            if (o == null || getClass() != o.getClass()) return false; // 类型检查
            Person2 p = (Person2) o;
            return age == p.age && Objects.equals(name, p.name);     // 字段比较
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);   // 用参与 equals 的字段
        }

        @Override
        public String toString() { return name + "(" + age + ")"; }
    }

    public static void main(String[] args) {

        // ==================== 练习1 ====================
        System.out.println("========== 练习1 ==========");
        Set<String> set = new HashSet<>();
        System.out.println("add Java: " + set.add("Java"));       // true
        set.add("Python"); set.add("C++");
        System.out.println("add Java(重复): " + set.add("Java")); // false（已存在）
        set.add("Go");
        System.out.println("size: " + set.size());                  // 4
        System.out.println("内容: " + set);                         // 无序
        System.out.println("contains Java: " + set.contains("Java")); // true
        set.remove("Go");
        System.out.println("删除Go后: " + set);

        /*
         * 📚 add 返回值：
         *    HashSet.add 返回 boolean——true 表示新增成功，false 表示元素已存在（未添加）。
         *    这比单纯 add 后查 size 更高效（一次调用就知道是否重复）。
         *
         * contains/remove 都是 O(1)（hash 定位 + 桶内少量比较）。
         */


        // ==================== 练习2 ====================
        System.out.println("\n========== 练习2 ==========");
        Set<Person2> persons = new HashSet<>();
        persons.add(new Person2("张三", 20));
        persons.add(new Person2("张三", 20));   // 逻辑相同 → 去重
        persons.add(new Person2("李四", 25));
        System.out.println("size: " + persons.size());   // 2 ✅

        /*
         * 📚 为什么必须同时重写 equals 和 hashCode？
         *
         * HashSet 去重两步走：
         *    1. hashCode 定位桶
         *    2. 桶内 equals 精确比较
         *
         * 若只重写 equals 不重写 hashCode：
         *    默认 hashCode 基于对象地址，两个 new Person2("张三",20) 地址不同 → hashCode 不同
         *    → 被分到不同桶 → 根本不会比较 equals → 两个都存进去 → size = 3（去重失败！）
         *
         * 协定（Java 规范）：
         *    - equals 相等的对象，hashCode 必须相等
         *    - hashCode 相等的对象，equals 不一定相等（正常哈希碰撞）
         *    - equals 用到的字段，hashCode 也应用到
         *
         * Objects.hash(name, age)：用所有参与 equals 的字段算 hash，保证一致性。
         *   底层是 Arrays.hashCode，组合多个字段成一个 int。
         *
         * ⚠️ 反面：只重写 hashCode 不重写 equals → 两个 hash 相同（同桶）但 equals 仍用默认地址比较 → 也去重失败。
         *    所以必须两者配套重写。
         */


        // ==================== 练习3 ====================
        System.out.println("\n========== 练习3 ==========");
        Set<String> linked = new LinkedHashSet<>();
        linked.add("C"); linked.add("A"); linked.add("B"); linked.add("A");
        System.out.println("LinkedHashSet: " + linked);   // [C, A, B]（插入顺序）

        Set<String> hash = new HashSet<>();
        hash.add("C"); hash.add("A"); hash.add("B"); hash.add("A");
        System.out.println("HashSet: " + hash);            // 顺序不保证

        /*
         * 📚 顺序差异根因：
         *    LinkedHashSet：HashMap + 一条双向链表记录插入顺序，遍历按链表 → 保序
         *    HashSet：纯 HashMap，遍历按桶数组顺序 → 无序
         *
         * 代价：LinkedHashSet 多一条链表的内存（每节点 prev/next 指针）。
         * 选择：需保序 → LinkedHashSet；不关心顺序 → HashSet（更快更省）。
         *
         * 注意：两者去重行为一致（都靠 hashCode/equals），只是遍历顺序不同。
         */


        // ==================== 练习4 ====================
        System.out.println("\n========== 练习4 ==========");
        NavigableSet<Integer> ts = new TreeSet<>();
        Collections.addAll(ts, 5, 2, 8, 1, 9, 3);
        System.out.println("升序: " + ts);              // [1,2,3,5,8,9]
        System.out.println("headSet(5): " + ts.headSet(5));   // [1,2,3] <5
        System.out.println("tailSet(5): " + ts.tailSet(5));   // [5,8,9] >=5
        System.out.println("subSet(2,8): " + ts.subSet(2, 8)); // [2,3,5] [2,8)

        TreeSet<Integer> desc = new TreeSet<>(Comparator.reverseOrder());
        Collections.addAll(desc, 5, 2, 8, 1, 9, 3);
        System.out.println("降序: " + desc);             // [9,8,5,3,2,1]

        /*
         * 📚 TreeSet 原理与选择：
         *
         * 1. 底层 TreeMap（红黑树），元素作 key。
         * 2. 自动排序：元素须 Comparable，或构造时传 Comparator。
         * 3. O(log n) 的 add/remove/contains（红黑树自平衡）。
         * 4. 范围查询 O(log n + k)：headSet/tailSet/subSet 返回视图（不是副本）。
         *    视图会随原集合变化而变（且对视图的修改反映到原集合）。
         *
         * 自然排序 vs 定制排序：
         *    - 自然排序：元素实现 Comparable<T>，如 Integer/String 都实现了
         *    - 定制排序：传 Comparator，可任意定义顺序（升降序、多字段）
         *
         * ⚠️ TreeSet 不允许 null（比较 null 会 NPE），HashSet/LinkedHashSet 允许一个 null。
         */


        // ==================== 练习5 ====================
        System.out.println("\n========== 练习5 ==========");
        Set<Integer> s1 = new HashSet<>(Arrays.asList(1, 2, 3, 4));
        Set<Integer> s2 = new HashSet<>(Arrays.asList(3, 4, 5, 6));

        // 并集（修改 s1，所以先复制）
        Set<Integer> union = new HashSet<>(s1);
        union.addAll(s2);
        System.out.println("并集: " + union);        // [1,2,3,4,5,6]

        // 交集
        Set<Integer> inter = new HashSet<>(s1);
        inter.retainAll(s2);
        System.out.println("交集: " + inter);        // [3,4]

        // 差集 s1 - s2
        Set<Integer> diff = new HashSet<>(s1);
        diff.removeAll(s2);
        System.out.println("差集(s1-s2): " + diff);  // [1,2]

        /*
         * 📚 集合运算方法：
         *    addAll → 并集（把另一个集合元素全加进来）
         *    retainAll → 交集（只保留两者都有的）
         *    removeAll → 差集（移除另一个集合里有的）
         *
         * 这些方法都修改原集合！所以要先 new HashSet<>(s1) 复制再操作，否则 s1 被破坏。
         *
         * 返回值：boolean，表示集合是否因此改变。
         *
         * 💡 Stream 写法（JDK 8+）：
         *    并集：Stream.concat(s1.stream(), s2.stream()).distinct().toList();
         *    交集：s1.stream().filter(s2::contains).toList();
         *    Stream 不修改原集合，但可读性对集合运算不如直接用 addAll 等。
         */


        // ==================== 练习6 ====================
        System.out.println("\n========== 练习6 ==========");
        String text = "to be or not to be that is the question";
        String[] words = text.split(" ");

        Set<String> unique = new HashSet<>(Arrays.asList(words));
        System.out.println("不重复单词数: " + unique.size());
        System.out.println("HashSet 内容: " + unique);

        Set<String> ordered = new LinkedHashSet<>(Arrays.asList(words));
        System.out.println("LinkedHashSet(保序): " + ordered);

        /*
         * 📚 去重统计场景：
         *
         * 1. new HashSet<>(collection)：用现有集合构造，自动去重。
         *    等价于逐个 add，O(n)。
         *
         * 2. 选择：
         *    - 只关心"有哪些不同单词" → HashSet
         *    - 还想保留首次出现顺序 → LinkedHashSet
         *    - 还想按字典序 → TreeSet
         *
         * 3. Stream.distinct() 也可去重，返回新流，不修改源。
         *
         * ⚠️ 陷阱：split(" ") 对多个连续空格会产出空字符串。
         *    健壮写法用 split("\\s+") 并过滤空串。
         *
         * 扩展：统计词频（不去重，计次数）→ 用 Map<String,Integer>（下节课 Map）。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }
}
