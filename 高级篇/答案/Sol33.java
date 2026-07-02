/**
 * 答案与详细讲解：Stream API
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.util.*;
import java.util.stream.*;

public class Sol33 {

    // 练习5 学生类
    static class Student {
        String name, major; int score;
        Student(String n, String m, int s) { name=n; major=m; score=s; }
        String getMajor() { return major; }
        public String toString() { return name+"("+score+")"; }
    }

    // 练习6 销售类
    static class Sale {
        String product, category; double amount;
        Sale(String p, String c, double a) { product=p; category=c; amount=a; }
        public String toString() { return product+":"+amount; }
    }

    public static void main(String[] args) {

        // ==================== 练习1：创建与中间操作 ====================
        System.out.println("========== 练习1 ==========");
        // 从 List 创建
        List<Integer> list = Arrays.asList(3, 1, 4, 1, 5, 9, 2, 6, 4);
        List<Integer> result1 = list.stream()
                .filter(n -> n % 2 == 0)      // 偶数
                .map(n -> n * n)              // 平方
                .distinct()                   // 去重
                .collect(Collectors.toList()); // 收集
        System.out.println("偶数平方去重: " + result1);

        // 从数组创建
        int[] arr = {1, 2, 3};
        int sum1 = Arrays.stream(arr).sum();

        // 其他创建方式
        Stream<String> s1 = Stream.of("a", "b", "c");
        Stream<Double> s2 = Stream.generate(() -> Math.random()).limit(3);
        IntStream range = IntStream.range(0, 5);   // 0,1,2,3,4
        System.out.println("range sum: " + range.sum() + ", arrays sum: " + sum1);

        /*
         * 📚 Stream 创建：
         *    集合：list.stream() / parallelStream()
         *    数组：Arrays.stream(arr)（返回 IntStream/LongStream/Stream<T>）
         *    值：Stream.of(a, b, c)
         *    生成：Stream.generate(supplier) / Stream.iterate(seed, next)
         *    范围：IntStream.range(0, n) [0,n) / rangeClosed(0,n) [0,n]
         *
         * 中间操作（惰性，返回 Stream）：
         *    filter(Predicate)：过滤
         *    map(Function)：转换
         *    flatMap：扁平化（一对多展开）
         *    distinct：去重（equals）
         *    sorted：排序（默认自然序或传 Comparator）
         *    peek(Consumer)：查看（调试用，不改变流）
         *    limit(n)/skip(n)：截取/跳过
         *
         * ⚠️ 中间操作惰性：不遇到终止操作不执行。
         *    peek 常用于调试查看中间值。
         *
         * 💡 IntStream.range 是生成数列的利器，避免手写循环。
         */


        // ==================== 练习2：终止操作 ====================
        System.out.println("\n========== 练习2 ==========");
        List<Integer> nums = Arrays.asList(1, 2, 3, 4, 5);

        // forEach（消费）
        nums.stream().forEach(n -> System.out.print(n + " "));
        System.out.println();

        // count
        long count = nums.stream().filter(n -> n > 2).count();
        System.out.println(">2 的个数: " + count);

        // reduce 求和
        int sum = nums.stream().reduce(0, Integer::sum);   // 初始0 + 累加
        System.out.println("和: " + sum);

        // min/max（Optional）
        Optional<Integer> min = nums.stream().min(Integer::compareTo);
        Optional<Integer> max = nums.stream().max(Integer::compareTo);
        System.out.println("min=" + min.get() + " max=" + max.get());

        // 匹配判断
        boolean anyMatch = nums.stream().anyMatch(n -> n > 4);     // 有>4
        boolean allMatch = nums.stream().allMatch(n -> n > 0);     // 全>0
        boolean noneMatch = nums.stream().noneMatch(n -> n > 10);  // 无>10
        System.out.println("any>4:" + anyMatch + " all>0:" + allMatch + " none>10:" + noneMatch);

        // findFirst/findAny
        Optional<Integer> first = nums.stream().filter(n -> n > 2).findFirst();
        System.out.println("第一个>2: " + first.get());

        /*
         * 📚 终止操作（触发 Stream 执行）：
         *
         * 遍历/消费：forEach(Consumer)
         * 聚合：count / reduce / sum / min / max / average
         * 收集：collect(Collector)（见练习3）
         * 匹配：anyMatch / allMatch / noneMatch（返回 boolean，短路）
         * 查找：findFirst / findAny（返回 Optional，短路）
         *
         * reduce 归约：
         *    reduce(初始, 累加函数)：如 reduce(0, Integer::sum) 求和
         *    reduce(累加函数)：返回 Optional（可能空流）
         *    reduce(初始, 累加, 合并)：并行用（三参版）
         *
         * Optional：
         *    min/max/findFirst 返回 Optional<T>（可能无元素）。
         *    避免 null，用 get/orElse/orElseThrow 处理。
         *    （34 课详讲 Optional）
         *
         * 短路：
         *    anyMatch 找到 true 即返回（不处理后续）。
         *    findFirst 找到第一个即返回。
         *    limit 只取需要的。
         *    无限流 + limit 能工作（如 Stream.generate().limit(10)）。
         *
         * ⚠️ Stream 只能消费一次！终止后再次操作抛 IllegalStateException。
         *    要复用：Supplier<Stream> 每次重新生成，或 collect 成集合再 stream。
         *
         * 💡 终止操作是"触发器"，没有终止操作中间操作不执行。
         *    调试时加 .peek(x -> System.out.println(x)) 看中间值。
         */


        // ==================== 练习3：collect 收集 ====================
        System.out.println("\n========== 练习3 ==========");
        List<String> words = Arrays.asList("Java", "Go", "Rust", "C");

        // toList / toSet
        List<String> upper = words.stream().map(String::toUpperCase).collect(Collectors.toList());
        System.out.println("大写: " + upper);

        // joining 拼接
        String joined = words.stream().collect(Collectors.joining(", ", "[", "]"));
        System.out.println("拼接: " + joined);   // [Java, Go, Rust, C]

        // groupingBy 分组
        Map<Integer, List<String>> byLen = words.stream().collect(Collectors.groupingBy(String::length));
        System.out.println("按长度分组: " + byLen);

        // counting 计数（配合 groupingBy）
        Map<Integer, Long> countByLen = words.stream().collect(Collectors.groupingBy(String::length, Collectors.counting()));
        System.out.println("每长度数量: " + countByLen);

        /*
         * 📚 collect 与 Collectors：
         *
         * collect 是最强大的终止操作，配合 Collectors 工具类：
         *    toList/toSet/toMap：收集成集合
         *    joining(分隔)：拼接字符串（可加前后缀）
         *    groupingBy(分类器)：分组，类似 SQL GROUP BY
         *    groupingBy(分类器, 下游收集器)：分组后对每组再操作（counting/summing/mapping）
         *    partitioningBy(谓词)：按 boolean 分两组
         *    counting/summingInt/averagingDouble：聚合统计
         *    reducing：归约
         *    collectingAndThen：收集后转换
         *
         * groupingBy 的下游收集器：
         *    groupingBy(major)                        → Map<Major, List<Student>>
         *    groupingBy(major, counting())            → Map<Major, Long>（每组数量）
         *    groupingBy(major, summingInt(score))     → Map<Major, Integer>（每组总分）
         *    groupingBy(major, mapping(name, toList)) → Map<Major, List<String>>（每组名字）
         *
         * collect 三参数版（手动）：
         *    collect(supplier, accumulator, combiner)（并行用）
         *    一般用 Collectors 工具即可。
         *
         * 💡 Collectors 是函数式数据处理的瑞士军刀，
         *    替代了大量手写循环+Map操作的代码。
         *
         * ⚠️ toList()（JDK 16+ 无参版）返回不可变 List；
         *    Collectors.toList() 返回可变 List。按需选。
         */


        // ==================== 练习4：flatMap ====================
        System.out.println("\n========== 练习4 ==========");
        List<List<Integer>> nested = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(4, 5),
                Arrays.asList(6, 7, 8, 9));
        List<Integer> flat = nested.stream().flatMap(Collection::stream).collect(Collectors.toList());
        System.out.println("扁平化: " + flat);

        // 字符串分词后扁平成字符
        String text = "Hello World Java";
        long distinctChars = Arrays.stream(text.split(" "))
                .flatMap(word -> word.chars().mapToObj(c -> (char) c))
                .distinct()
                .count();
        System.out.println("不同字符数: " + distinctChars);

        /*
         * 📚 flatMap 扁平化：
         *
         * map：一对一（Stream<T> → Stream<R>）
         * flatMap：一对多展开（Stream<T> → 每个 T 产生一个 Stream → 合并成一个 Stream）
         *
         * 示例：
         *    List<List<Integer>> → stream → flatMap(List::stream) → List<Integer>
         *    每个 List 展开成元素，合并。
         *
         * 字符串分词：
         *    "Hello World" split → ["Hello","World"]
         *    flatMap(word -> word.chars().mapToObj(c->(char)c))
         *    每个词展开成字符流，合并成字符流 → distinct → count
         *
         * 应用：
         *    - 嵌套结构展平（List<List>、Map<K,List>）
         *    - 一对多关系展开（Order → OrderItems）
         *    - 分词、拆字符
         *
         * 对比 map：
         *    map 返回 Stream<R>（一对一）。
         *    flatMap 返回 Stream（每个元素产生一个流，合并）。
         *    用 map 处理嵌套会得到 Stream<Stream<R>>（未展平），用 flatMap 才展平。
         *
         * 💡 类似关系：CompletableFuture thenApply vs thenCompose（32 课）。
         *    思想一致：map 保持结构，flatMap 展平嵌套。
         *
         * ⚠️ 注意：
         *    - flatMap 的函数返回 Stream（不是值）。
         *    - word.chars() 返回 IntStream，mapToObj 转 Stream<Character>。
         *    - 基本类型流（IntStream）和对象流（Stream<Integer>）要转换。
         */


        // ==================== 练习5：分组与分区 ====================
        System.out.println("\n========== 练习5 ==========");
        List<Student> students = Arrays.asList(
            new Student("张三", "CS", 85), new Student("李四", "CS", 55),
            new Student("王五", "Math", 90), new Student("赵六", "Math", 45),
            new Student("钱七", "CS", 70));

        // 按专业分组
        Map<String, List<Student>> byMajor = students.stream().collect(Collectors.groupingBy(Student::getMajor));
        System.out.println("按专业分组: " + byMajor);

        // 每专业人数
        Map<String, Long> majorCount = students.stream().collect(Collectors.groupingBy(Student::getMajor, Collectors.counting()));
        System.out.println("每专业人数: " + majorCount);

        // 按及格分区
        Map<Boolean, List<Student>> byPass = students.stream().collect(Collectors.partitioningBy(s -> s.score >= 60));
        System.out.println("及格: " + byPass.get(true));
        System.out.println("不及格: " + byPass.get(false));

        // 多级分组：先按专业，再按及格
        Map<String, Map<Boolean, List<Student>>> multi = students.stream()
                .collect(Collectors.groupingBy(Student::getMajor,
                        Collectors.partitioningBy(s -> s.score >= 60)));
        System.out.println("多级分组: " + multi);

        /*
         * 📚 分组 groupingBy 与分区 partitioningBy：
         *
         * groupingBy(分类器)：按分类器的返回值分组（任意 key）。
         *    分类器是 Function<T,K>，返回分组 key。
         *    如 Student::getMajor 返回专业字符串作 key。
         *
         * partitioningBy(谓词)：按 boolean 分两组（true/false）。
         *    是 groupingBy 的特例（key 固定 boolean）。
         *    比分组更高效（两桶，预知）。
         *
         * 多级分组：
         *    groupingBy(第一级分类, groupingBy(第二级分类)) → 嵌套 Map。
         *    先按专业分组，每组内再按及格分区。
         *
         * 下游收集器：
         *    groupingBy(classifier, downstream)
         *    downstream 对每组再聚合：counting / summing / averaging / mapping / toList。
         *    如 groupingBy(major, averagingInt(score)) → 每专业平均分。
         *
         * 应用：
         *    - 统计报表（按维度分组聚合）
         *    - 数据分类
         *    - 类似 SQL GROUP BY + 聚合函数
         *
         * 💡 这类操作是 Stream 的精华，替代了传统 for + Map 的冗长代码。
         *
         * ⚠️ 注意：
         *    - groupingBy 默认 HashMap（无序），需有序用 groupingBy(classifier, TreeMap::new, downstream)。
         *    - 分组的 key 要正确实现 hashCode/equals（自定义对象作 key 时）。
         *    - 多级嵌套太深可读性差，考虑封装。
         */


        // ==================== 练习6：销售数据分析 ====================
        System.out.println("\n========== 练习6 ==========");
        List<Sale> sales = Arrays.asList(
            new Sale("笔记本电脑", "电子", 8000), new Sale("鼠标", "电子", 100),
            new Sale("键盘", "电子", 300), new Sale("小说", "图书", 50),
            new Sale("教材", "图书", 120), new Sale("耳机", "电子", 500));

        // 按类别分组求总金额
        Map<String, Double> totalByCategory = sales.stream()
                .collect(Collectors.groupingBy(s -> s.category, Collectors.summingDouble(s -> s.amount)));
        System.out.println("各类别总金额: " + totalByCategory);

        // 金额最大的销售
        Optional<Sale> topSale = sales.stream().max(Comparator.comparingDouble(s -> s.amount));
        System.out.println("最大金额: " + topSale.get());

        // 按金额降序取前3
        List<Sale> top3 = sales.stream()
                .sorted(Comparator.comparingDouble((Sale s) -> s.amount).reversed())
                .limit(3)
                .collect(Collectors.toList());
        System.out.println("前3: " + top3);

        // 总金额和平均
        double total = sales.stream().mapToDouble(s -> s.amount).sum();
        double avg = sales.stream().mapToDouble(s -> s.amount).average().orElse(0);
        System.out.printf("总金额 %.2f, 平均 %.2f%n", total, avg);

        /*
         * 📚 综合：数据分析
         *
         * 典型分析操作（Stream 一气呵成）：
         *    1. 分组聚合：groupingBy + summingDouble → 按维度汇总
         *    2. 极值：max(Comparator) → Optional
         *    3. 排序取前N：sorted + limit
         *    4. 统计：mapToDouble().sum() / average() / count()
         *
         * Comparator.comparingDouble(keyExtractor)：
         *    按 key 比较构造 Comparator。
         *    .reversed() 反序。
         *    .thenComparing 多字段。
         *
         * mapToDouble：
         *    Stream<Sale> → DoubleStream（避免装箱），sum/average 高效。
         *    对应 IntStream/LongStream 用于整数/长整数。
         *
         * 并行流（可选）：
         *    sales.parallelStream()... 或 stream().parallel()
         *    自动用 ForkJoinPool 并行处理。
         *    适合大数据集 CPU 密集计算。
         *
         *    ⚠️ 并行注意：
         *    - 操作须无状态、无副作用（forEach 改共享状态有竞态）
         *    - 用公共 ForkJoinPool，阻塞操作（如 IO）拖累全局
         *    - 小数据并行反而慢（线程切换开销）
         *    - collect 的 combiner 用于合并各线程结果
         *
         * 💡 Stream 让数据分析声明式、可组合。
         *    对比传统 for + Map 的命令式代码，Stream 简洁且易并行。
         *    但要理解惰性、短路、单次消费等特性，避免误用。
         *
         * ⚠️ 性能：简单遍历用 for 可能比 Stream 快（Stream 有创建开销）。
         *    大数据/可并行场景 Stream 优势明显。
         *    别为用而用，按场景选。
         *
         * 扩展：
         *    - IntSummaryStatistics：一次统计 count/sum/min/avg/max
         *      sales.stream().mapToInt(...).summaryStatistics()
         *    - Collectors.teeing（JDK 12+）：一次收集多个结果
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }
}
