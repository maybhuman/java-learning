/**
 * 答案与详细讲解：集合框架 - Map
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.util.*;
import java.util.stream.Collectors;

public class Sol16 {

    public static void main(String[] args) {

        // ==================== 练习1：HashMap 基本操作 ====================
        System.out.println("========== 练习1 ==========");

        Map<String, Integer> scores = new HashMap<>();
        scores.put("张三", 85);
        scores.put("李四", 92);
        scores.put("王五", 55);
        scores.put("赵六", 78);
        scores.put("钱七", 88);

        // 查询
        System.out.println("李四成绩: " + scores.get("李四"));      // 92，O(1)
        System.out.println("孙八(不存在): " + scores.get("孙八")); // null
        System.out.println("孙八(默认值): " + scores.getOrDefault("孙八", -1));  // -1

        // 修改
        scores.put("王五", 60);                  // put 既是添加也是覆盖
        scores.merge("赵六", 5, Integer::sum);   // 赵六 +5 → 83

        // 删除
        scores.remove("钱七");

        // 遍历：三种方式
        // 方式1：entrySet（最推荐，一次拿到 key+value）
        for (Map.Entry<String, Integer> e : scores.entrySet()) {
            System.out.println("  " + e.getKey() + " = " + e.getValue());
        }
        // 方式2：keySet（只需 key 时用，但取 value 要再 get 一次，entrySet 更高效）
        for (String name : scores.keySet()) { /* scores.get(name) */ }
        // 方式3：forEach（JDK 8+，简洁）
        scores.forEach((k, v) -> {});

        /*
         * 📚 HashMap 原理：
         * 1. JDK 8：数组 + 链表 + 红黑树（同 HashSet，因为 HashSet 就是包了 HashMap）。
         * 2. key 的 hashCode 定位桶，桶内用 equals 比较 key。
         * 3. 初始容量 16，负载因子 0.75（元素数 > 容量×0.75 时扩容翻倍）。
         * 4. put/get/remove 平均 O(1)。
         *
         * 💡 getOrDefault：key 不存在时返回默认值，避免 null 判断，比 get 后判 null 优雅。
         *    merge(key, value, remappingFunction)：key 存在则用函数合并旧值与新值，不存在则 put。
         *    常用于计数：map.merge(k, 1, Integer::sum)。
         *
         * ⚠️ put 覆盖语义：同 key 的 put 会覆盖旧 value，返回旧 value。
         *    若只想"不存在时才放"用 putIfAbsent。
         */


        // ==================== 练习2：词频统计 ====================
        System.out.println("\n========== 练习2 ==========");

        String text = "apple banana apple cherry banana apple orange banana";
        Map<String, Integer> freq = new HashMap<>();

        // 解法1：merge（最简洁）
        for (String w : text.split(" ")) {
            freq.merge(w, 1, Integer::sum);   // 存在则 旧值+1，不存在则放 1
        }
        System.out.println("词频: " + freq);

        // 解法2：getOrDefault（更直观）
        Map<String, Integer> freq2 = new HashMap<>();
        for (String w : text.split(" ")) {
            freq2.put(w, freq2.getOrDefault(w, 0) + 1);
        }

        // 解法3：Stream（JDK 8+ 函数式）
        Map<String, Long> freq3 = Arrays.stream(text.split(" "))
                .collect(Collectors.groupingBy(w -> w, Collectors.counting()));
        System.out.println("Stream 词频: " + freq3);

        /*
         * 📚 词频统计的演进：
         *    旧：if (map.containsKey(k)) map.put(k, map.get(k)+1); else map.put(k,1);
         *        —— 两次 hash 查找，啰嗦。
         *    JDK 8：merge / getOrDefault / computeIfAbsent 简化。
         *
         * merge(k, v, f)：
         *    - k 不存在或值为 null → 直接 put(k, v)
         *    - k 存在 → put(k, f.apply(旧值, v))
         *    计数场景：merge(word, 1, Integer::sum) 一行搞定。
         *
         * Stream groupingBy + counting：
         *    声明式，适合复杂聚合。注意 counting 返回 Long。
         */


        // ==================== 练习3：分组 ====================
        System.out.println("\n========== 练习3 ==========");

        List<Student2> students = Arrays.asList(
                new Student2("张三", "CS"),
                new Student2("李四", "CS"),
                new Student2("王五", "Math"),
                new Student2("赵六", "Math"),
                new Student2("钱七", "CS"));
        // 按专业分组：Map<专业, List<学生>>
        Map<String, List<Student2>> byMajor = new HashMap<>();
        for (Student2 s : students) {
            byMajor.computeIfAbsent(s.major, k -> new ArrayList<>()).add(s);
        }
        byMajor.forEach((m, list) -> System.out.println("  " + m + ": " + list.size() + "人"));

        // Stream 写法
        Map<String, List<Student2>> byMajor2 = students.stream()
                .collect(Collectors.groupingBy(s -> s.major));

        /*
         * 📚 computeIfAbsent(k, f)：
         *    - k 不存在 → 调用 f(k) 生成默认值并 put，返回该值
         *    - k 存在 → 返回现有值，不调 f
         *    分组场景：map.computeIfAbsent(key, k -> new ArrayList<>()).add(item)
         *    比手动 containsKey + put 简洁且只查一次。
         *
         * Stream groupingBy(classifier)：
         *    一行完成分组，收集器强大。变体：
         *    - groupingBy(classifier, counting())：分组计数
         *    - groupingBy(classifier, mapping(mapper, downstream))：分组后映射
         *
         * 💡 现代 Java 优先 Stream + Collectors 处理分组聚合，可读性好。
         */


        // ==================== 练习4：LRU 缓存 ====================
        System.out.println("\n========== 练习4 ==========");

        // LinkedHashMap 访问顺序模式 = 天然 LRU
        LinkedHashMap<String, Integer> lru = new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
                return size() > 3;   // 超过3个就淘汰最久未访问的
            }
        };
        lru.put("A", 1); lru.put("B", 2); lru.put("C", 3);
        System.out.println("初始: " + lru);               // [A,B,C]
        lru.get("A");                                       // 访问A → A移到末尾
        lru.put("D", 4);                                   // 超容量，淘汰最久未用（B）
        System.out.println("访问A后加D: " + lru);           // [C,A,D]

        /*
         * 📚 LinkedHashMap 实现 LRU 原理：
         *
         * 1. 构造参数 accessOrder=true：开启访问顺序模式。
         *    每次 get/put 访问的 entry 移到链表末尾 → 链表头=最久未访问。
         * 2. 重写 removeEldestEntry：返回 true 时自动淘汰头部（最久未用）。
         *    结合 size() > 容量 判断，实现固定容量的 LRU 缓存。
         *
         * 注意：LinkedHashMap 非线程安全，多线程用 Collections.synchronizedMap 包裹，
         *    或用 Caffeine/Guava Cache。
         *
         * 这是面试常考点：LRU 的经典实现就是 LinkedHashMap + accessOrder + removeEldestEntry。
         */


        // ==================== 练习5：TreeMap ====================
        System.out.println("\n========== 练习5 ==========");

        // 按自然顺序（String 字典序）
        TreeMap<String, Integer> tm = new TreeMap<>();
        tm.put("Charlie", 80); tm.put("Alice", 90); tm.put("Bob", 70);
        System.out.println("升序: " + tm);                // {Alice=90, Bob=70, Charlie=80}

        // 降序
        TreeMap<String, Integer> tmDesc = new TreeMap<>(Comparator.reverseOrder());
        tmDesc.putAll(tm);
        System.out.println("降序: " + tmDesc);

        // 范围查询
        System.out.println("firstKey: " + tm.firstKey());   // Alice
        System.out.println("lastKey: " + tm.lastKey());      // Charlie
        System.out.println("headMap(Bob): " + tm.headMap("Bob"));  // {Alice=90} <Bob

        /*
         * 📚 TreeMap：
         * 1. 底层红黑树，按 key 排序。
         * 2. O(log n) 的 put/get/remove。
         * 3. key 须 Comparable 或传 Comparator。
         * 4. 支持范围查询/首尾：firstKey/lastKey/headMap/tailMap/subMap。
         *
         * 选择：
         *    - 不关心顺序、最快 → HashMap（默认首选）
         *    - 需按 key 排序/范围查询 → TreeMap
         *    - 需保插入顺序 → LinkedHashMap
         *
         * ⚠️ TreeMap key 不能为 null（比较 null 抛 NPE），HashMap 允许一个 null key。
         */


        // ==================== 练习6：嵌套 Map ====================
        System.out.println("\n========== 练习6 ==========");

        // Map<学生, Map<课程, 分数>>
        Map<String, Map<String, Integer>> gradeBook = new HashMap<>();

        // 1. 添加成绩
        addGrade(gradeBook, "张三", "Math", 90);
        addGrade(gradeBook, "张三", "English", 85);
        addGrade(gradeBook, "李四", "Math", 78);
        addGrade(gradeBook, "李四", "English", 92);

        // 2. 查询某学生所有成绩
        System.out.println("张三成绩: " + gradeBook.get("张三"));

        // 3. 某学生平均分
        gradeBook.forEach((student, grades) -> {
            double avg = grades.values().stream().mapToInt(Integer::intValue).average().orElse(0);
            System.out.printf("  %s 平均分: %.2f%n", student, avg);
        });

        // 4. 某课程最高分
        String course = "Math";
        Map.Entry<String, Integer> top = gradeBook.entrySet().stream()
                .filter(e -> e.getValue().containsKey(course))
                .map(e -> Map.entry(e.getKey(), e.getValue().get(course)))
                .max(Map.Entry.comparingByValue())
                .orElse(null);
        System.out.println(course + " 最高分: " + top);

        /*
         * 📚 嵌套 Map（Map 的 value 又是 Map）：
         *
         * 1. 适合多维数据：学生→课程→分数。
         * 2. 添加时要先确保内层 Map 存在（computeIfAbsent）：
         *    gradeBook.computeIfAbsent(student, k -> new HashMap<>()).put(course, score);
         *
         * 3. Stream 处理嵌套结构：flatMap 展开，或逐层 filter/map。
         *
         * ⚠️ 陷阱：
         *    - 直接 gradeBook.get(student).put(...) 若内层 Map 不存在会 NPE，必须先 computeIfAbsent。
         *    - 嵌套太深可读性差，超过2层考虑封装成类（Student 内含 Map<课程,分数>）。
         *
         * 💡 设计建议：Map<K, Map<K2, V>> 超过两层时，定义领域类更清晰：
         *    class Student { Map<String,Integer> scores; } 而非裸嵌套 Map。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ==================== 练习6 辅助方法 ====================
    static void addGrade(Map<String, Map<String, Integer>> book, String student, String course, int score) {
        book.computeIfAbsent(student, k -> new HashMap<>()).put(course, score);
    }

    // ==================== 学生类 ====================
    static class Student2 {
        String name; String major;
        Student2(String name, String major) { this.name = name; this.major = major; }
        @Override public String toString() { return name; }
    }
}
