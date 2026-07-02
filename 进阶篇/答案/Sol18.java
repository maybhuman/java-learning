/**
 * 答案与详细讲解：泛型
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.util.*;

public class Sol18 {

    // ==================== 练习1：泛型类 Pair ====================
    static class Pair<T, U> {
        private final T first;
        private final U second;

        Pair(T first, U second) { this.first = first; this.second = second; }

        public T getFirst() { return first; }
        public U getSecond() { return second; }

        @Override
        public String toString() { return "(" + first + ", " + second + ")"; }
    }

    public static void main(String[] args) {

        // ==================== 练习1 ====================
        System.out.println("========== 练习1 ==========");
        Pair<String, Integer> p1 = new Pair<>("Java", 17);
        Pair<Double, String> p2 = new Pair<>(3.14, "PI");
        System.out.println(p1);   // (Java, 17)
        System.out.println(p2);   // (3.14, PI)

        /*
         * 📚 泛型类：
         * 1. <T, U> 是类型参数（占位符），使用时传入具体类型（String, Integer）。
         * 2. 编译期类型检查：new Pair<String,Integer> 传入非 String 会编译错误。
         * 3. 不用泛型的话只能用 Object，取值要强转，运行时才暴露类型错误。
         *
         * 命名约定：T(Type), E(Element), K(Key), V(Value), R(Result)。
         */


        // ==================== 练习2 ====================
        System.out.println("\n========== 练习2 ==========");
        List<String> strs = Arrays.asList("A", "B", "C");
        List<Integer> ints = Arrays.asList(1, 2, 3);
        System.out.println("第一个: " + getFirst(strs));      // A
        System.out.println("第一个: " + getFirst(ints));      // 1
        System.out.println("反转: " + reverse(strs));         // [C, B, A]

        /*
         * 📚 泛型方法：
         * 1. <T> 声明在返回类型前，表示这是泛型方法（与所在类是否泛型无关）。
         * 2. 类型推断：调用时不写 <String>，编译器从实参推断 T=String。
         * 3. 一个泛型方法可被不同类型调用，复用代码且类型安全。
         *
         * 对比重载：不用泛型要为 String/Integer/... 各写一个 getFirst，泛型一个方法搞定。
         */


        // ==================== 练习3 ====================
        System.out.println("\n========== 练习3 ==========");
        List<String> ls = new ArrayList<>();
        List<Integer> li = new ArrayList<>();
        System.out.println("List<String> class: " + ls.getClass());   // java.util.ArrayList
        System.out.println("List<Integer> class: " + li.getClass()); // java.util.ArrayList
        System.out.println("相同? " + (ls.getClass() == li.getClass()));   // true

        /*
         * 📚 类型擦除（Type Erasure）：
         *
         * 泛型是编译期机制：编译后 List<String> 和 List<Integer> 都擦除为 List（原始类型），
         * 运行时只有一个 ArrayList.class，无法区分泛型参数。
         *
         * 擦除的影响：
         * 1. getClass() 相同（如上）。
         * 2. 不能 new T()（运行时不知道 T 是什么）。
         * 3. 不能 new T[]、不能创建泛型数组（类型不协变+擦除导致）。
         * 4. 不能用基本类型作泛型参数（List<int> 不行，用 List<Integer>）。
         * 5. 静态字段/方法不能引用类的泛型参数（类泛型是实例级的，静态属于类）。
         * 6. catch 不能 catch 泛型异常类。
         *
         * 为什么擦除？向后兼容：JDK 5 引入泛型时，为兼容 JDK 1.4 的非泛型集合，
         *    选择编译期擦除而非运行时保留（C# 是运行时保留，叫 reified 泛型）。
         *
         * 擦除的"补偿"：需要运行时类型信息时传 Class<T>：
         *    <T> T newInstance(Class<T> clazz) { return clazz.newInstance(); }
         *
         * ⚠️ 陷阱：运行时 instanceof List<String> 是错的（泛型擦除），只能 instanceof List。
         *    且 List<String>.class 不存在，只能 List.class。
         */


        // ==================== 练习4 ====================
        System.out.println("\n========== 练习4 ==========");
        List<Integer> ints2 = Arrays.asList(1, 2, 3);
        List<Double> dbls = Arrays.asList(1.5, 2.5);
        System.out.println("整数和: " + sum(ints2));    // 6.0
        System.out.println("浮点和: " + sum(dbls));    // 4.0

        /*
         * 📚 上界通配符 ? extends T：
         *
         * List<? extends Number> 表示"Number 或其子类的 List"。
         *    可以是 List<Integer>、List<Double>、List<Number>。
         *
         * 为什么能读不能写？
         *    编译器只知道"元素是 Number 的某个子类"，但不知道具体是哪个子类。
         *    List<? extends Number> 可能是 List<Integer>，往里 add Double 会污染类型。
         *    为保证类型安全，编译器禁止 add（除 null 外）。
         *
         * 读：get 返回 Number（一定是 Number 或子类，安全地当 Number 读）。
         *
         * PECS 原则（Producer Extends, Consumer Super）：
         *    - 如果是"生产者"（提供数据，只读）→ ? extends T
         *    - 如果是"消费者"（接收数据，只写）→ ? super T
         *    本例 sum 只读取求和 → 用 ? extends Number（生产者）。
         */


        // ==================== 练习5 ====================
        System.out.println("\n========== 练习5 ==========");
        List<Integer> toInt = new ArrayList<>();
        List<Number> toNum = new ArrayList<>();
        addNumbers(toInt);
        addNumbers(toNum);
        System.out.println("List<Integer>: " + toInt);   // [1,2,3]
        System.out.println("List<Number>: " + toNum);    // [1,2,3]

        /*
         * 📚 下界通配符 ? super T：
         *
         * List<? super Integer> 表示"Integer 或其父类的 List"。
         *    可以是 List<Integer>、List<Number>、List<Object>。
         *
         * 为什么能 add Integer？
         *    无论是 List<Integer>/Number/Object，都能安全存 Integer（Integer 是它们子类）。
         *    所以 add Integer 安全。
         *
         * 为什么 get 只能当 Object？
         *    不知道具体是 List<Integer> 还是 List<Object>，
         *    唯一能确定的是元素是 Object（最上界），所以 get 返回 Object。
         *
         * PECS：addNumbers 是消费者（接收数据，只写）→ ? super Integer。
         *
         * 经典例子 Collections.copy(dest, src)：
         *    dest 是消费者 → List<? super T>
         *    src 是生产者 → List<? extends T>
         */


        // ==================== 练习6 ====================
        System.out.println("\n========== 练习6 ==========");
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1); map.put("b", 2);
        Cache<String, Integer> cache = Cache.from(map);
        System.out.println("a: " + cache.get("a"));     // 1
        cache.put("c", 3);
        System.out.println("size: " + cache.size());     // 3
        cache.remove("a");
        System.out.println("a 存在? " + (cache.get("a") != null));   // false

        /*
         * 📚 泛型的价值：类型安全
         *
         * 不用泛型：Cache 用 Object 存，get 返回 Object 要强转，
         *    且能存任意类型混合，运行时 ClassCastException。
         *
         * 用泛型 Cache<String,Integer>：
         *    - put 只能放 String→Integer（编译期检查）
         *    - get 直接返回 Integer，无需强转
         *    - 不同类型的 Cache 不会混淆
         *
         * 泛型方法 from：从 Map 构造 Cache，类型参数从实参推断。
         *
         * 💡 泛型 = 编译期类型检查 + 代码复用，
         *    代价是类型擦除带来的运行时限制（见练习3）。
         *
         * ⚠️ 常见错误：
         *    - Cache<int>（基本类型不行，用 Integer）
         *    - new T()（擦除，不能实例化类型参数，传 Class<T> 解决）
         *    - static 字段用类泛型参数 T（静态属于类，无实例类型，不允许）
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ==================== 练习2 泛型方法 ====================
    static <T> T getFirst(List<T> list) {
        return list.isEmpty() ? null : list.get(0);
    }

    static <T> List<T> reverse(List<T> list) {
        List<T> result = new ArrayList<>(list);   // 复制，不改原 list
        Collections.reverse(result);
        return result;
    }

    // ==================== 练习4 上界通配符 ====================
    static double sum(List<? extends Number> list) {
        double total = 0;
        for (Number n : list) total += n.doubleValue();   // 安全地当 Number 读
        return total;
        // list.add(1);  // ❌ 编译错误：不能往 ? extends 写（除 null）
    }

    // ==================== 练习5 下界通配符 ====================
    static void addNumbers(List<? super Integer> list) {
        list.add(1); list.add(2); list.add(3);   // add Integer 安全
        // Integer x = list.get(0);  // ❌ 只能 Object o = list.get(0);
    }

    // ==================== 练习6 泛型 Cache ====================
    static class Cache<K, V> {
        private final Map<K, V> data = new HashMap<>();

        public void put(K key, V value) { data.put(key, value); }
        public V get(K key) { return data.get(key); }
        public void remove(K key) { data.remove(key); }
        public int size() { return data.size(); }

        // 泛型静态方法（不能用类的 K,V，要自己声明）
        public static <K, V> Cache<K, V> from(Map<K, V> map) {
            Cache<K, V> c = new Cache<>();
            c.data.putAll(map);
            return c;
        }
    }
}
