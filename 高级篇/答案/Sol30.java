/**
 * 答案与详细讲解：反射机制
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.lang.reflect.*;
import java.util.Arrays;

public class Sol30 {

    // 练习3/6 用的目标类
    static class User3 {
        private String name = "init";
        public String getName() { return name; }
    }

    interface GreetService {
        String greet(String name);
    }

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：获取 Class 对象 ====================
        System.out.println("========== 练习1 ==========");
        Class<String> c1 = String.class;                          // 1. 类名.class
        Class<?> c2 = "".getClass();                             // 2. 实例.getClass()
        Class<?> c3 = Class.forName("java.lang.String");         // 3. forName
        System.out.println("三者同一对象? " + (c1 == c2 && c2 == c3));   // true

        /*
         * 📚 Class 对象：
         * 1. 类名.class：编译时已知类型，最简洁。
         * 2. 实例.getClass()：运行时有实例时用。
         * 3. Class.forName(全限定名)：按字符串运行时加载，最灵活（配置驱动）。
         *
         * 为什么同一对象？
         *    类加载时 JVM 在方法区/元空间创建唯一的 Class 对象，全局共享。
         *    三种方式拿到的是同一个，== 成立。
         *    这也是反射能"操作类"的基础——Class 是类的运行时镜像。
         *
         * ⚠️ forName 抛 ClassNotFoundException（类不存在），需处理。
         *    且会触发类初始化（static 块执行），类名.class 不会触发初始化。
         */


        // ==================== 练习2：创建实例 + 调用方法 ====================
        System.out.println("\n========== 练习2 ==========");
        Class<?> clazz = Class.forName("java.lang.StringBuilder");
        Object sb = clazz.getDeclaredConstructor().newInstance();   // JDK9+ 推荐
        Method append = clazz.getMethod("append", String.class);
        append.invoke(sb, "Hello");
        append.invoke(sb, " Reflection");
        Method toString = clazz.getMethod("toString");
        System.out.println("结果: " + toString.invoke(sb));   // Hello Reflection

        /*
         * 📚 反射创建实例 + 调用方法：
         *
         * 创建实例：
         *    JDK 9+：clazz.getDeclaredConstructor().newInstance()
         *    旧（废弃）：clazz.newInstance()（不能传参、不能调有参构造）
         *
         * 调用方法：
         *    getMethod("方法名", 参数类型.class...)：取 public 方法
         *    method.invoke(对象, 参数...)：调用，返回 Object
         *
         * getMethod vs getDeclaredMethod：
         *    getMethod：public（含继承的 public）
         *    getDeclaredMethod：本类声明的所有（含 private，不含继承）
         *
         * ⚠️ 注意：
         *    - 参数类型必须精确匹配（getMethod("append", String.class)），
         *      写错抛 NoSuchMethodException。
         *    - 基本类型参数用 int.class（不是 Integer.class）。
         *    - 返回值是 Object，需强转。
         *
         * 性能：反射调用比直接调用慢几十倍（方法查找、装箱、安全检查），
         *    频繁调用缓存 Method 对象，热路径避免反射。
         */


        // ==================== 练习3：读写私有字段 ====================
        System.out.println("\n========== 练习3 ==========");
        User3 user = new User3();
        Field f = User3.class.getDeclaredField("name");
        f.setAccessible(true);                 // 突破 private
        System.out.println("原值: " + f.get(user));   // init
        f.set(user, "反射修改");
        System.out.println("新值: " + f.get(user));   // 反射修改

        /*
         * 📚 反射访问私有字段：
         *
         * getDeclaredField("name")：取声明的字段（含 private）。
         *    getField 只能取 public。
         *
         * setAccessible(true)：突破访问控制，能读 private。
         *    否则访问 private 抛 IllegalAccessException。
         *
         * setAccessible 的作用与风险：
         *    作用：绕过 Java 访问检查，访问/修改 private 成员。
         *    风险：
         *    1. 破坏封装：能改不该改的字段（如改 String 的 value，破坏不可变性）
         *    2. 安全：SecurityManager 可能禁止
         *    3. 模块系统：JDK 9+ 对非开放模块抛 InaccessibleObjectException
         *
         * 应用：框架内部（Spring 注入 private 字段）、序列化（Jackson 读 private）。
         *
         * ⚠️ 反射改 final 字段也行（但 JVM 可能内联常量，修改未必生效），
         *    改 String 等不可变对象内部会破坏其不变性，极危险。
         *
         * 💡 业务代码慎用 setAccessible，框架/工具才用。
         */


        // ==================== 练习4：遍历成员 ====================
        System.out.println("\n========== 练习4 ==========");
        Method[] methods = String.class.getDeclaredMethods();
        Arrays.stream(methods)
              .map(Method::getName)
              .filter(n -> n.startsWith("index"))
              .distinct()
              .forEach(n -> System.out.println("  方法: " + n));
        Field[] fields = String.class.getDeclaredFields();
        System.out.println("String 声明字段数: " + fields.length);

        /*
         * 📚 遍历类成员：
         *
         * getDeclaredMethods()：本类声明的所有方法（含 private，不含继承）。
         * getMethods()：所有 public 方法（含继承自 Object 等）。
         * getDeclaredFields()/getFields()：同理。
         * getConstructors()：构造器。
         *
         * 应用：
         *    - 框架扫描类结构（Spring 扫描 @Autowired 字段、@RequestMapping 方法）
         *    - 序列化遍历字段（toJson）
         *    - IDE/工具的代码分析
         *
         * ⚠️ 注意：
         *    - getMethods 包含继承的 public（很多），通常需 filter。
         *    - 反射拿到的 Method/Field 数组每次是新数组（修改不影响类）。
         *    - 泛型信息：getGenericReturnType/getGenericType 能拿泛型（Type）。
         *
         * 💡 Stream + 反射是处理类结构的优雅方式。
         */


        // ==================== 练习5：动态代理 ====================
        System.out.println("\n========== 练习5 ==========");
        GreetService target = name -> "你好, " + name;
        GreetService proxy = (GreetService) Proxy.newProxyInstance(
            GreetService.class.getClassLoader(),
            new Class[]{GreetService.class},
            (p, method, args2) -> {
                System.out.println("[日志] 调用 " + method.getName() + " 参数=" + Arrays.toString(args2));
                Object result = method.invoke(target, args2);   // 反射调真实对象
                System.out.println("[日志] 返回 " + result);
                return result;
            }
        );
        System.out.println(proxy.greet("张三"));

        /*
         * 📚 动态代理（JDK Proxy）：
         *
         * Proxy.newProxyInstance(loader, interfaces, handler)：
         *    运行时生成实现了 interfaces 的代理类实例。
         *    代理类的方法调用 → 转发到 InvocationHandler.invoke。
         *
         * InvocationHandler.invoke(proxy, method, args)：
         *    - proxy：代理对象本身（一般不用，避免递归）
         *    - method：被调用的方法
         *    - args：参数
         *    - 返回值：方法的返回
         *
         * 原理：Proxy 运行时生成字节码（代理类），实现接口，
         *    方法体调用 handler.invoke。这是 AOP 的基础。
         *
         * 应用：
         *    - Spring AOP（JDK 代理接口）
         *    - MyBatis Mapper（接口方法转 SQL 调用）
         *    - RPC 远程调用 stub
         *    - 日志/事务/权限等横切逻辑
         *
         * 局限：JDK Proxy 只能代理接口。
         *    代理普通类用 CGLIB（生成子类，重写方法）。
         *    Spring：有接口用 JDK 代理，无接口用 CGLIB。
         *
         * ⚠️ 注意：
         *    - 代理对象是接口的实现，不是目标类子类。
         *    - final 方法不能被 CGLIB 代理（不能重写）。
         *    - handler.invoke 里 method.invoke(target,...) 调真实对象，别调 proxy（递归）。
         *
         * 💡 AOP 示意：invoke 里 target 前后加日志/事务/权限 = 横切关注点。
         *    这就是 @Transactional、@Async 等注解的底层机制。
         */


        // ==================== 练习6：简易 JSON 序列化 ====================
        System.out.println("\n========== 练习6 ==========");
        Point point = new Point();
        point.x = 10; point.y = 20; point.name = "原点";
        System.out.println(toJson(point));

        /*
         * 📚 简易 JSON 序列化（反射读字段）：
         *
         * 实现：遍历 getDeclaredFields，setAccessible，取字段名和值，拼 JSON。
         *
         * Jackson/Gson 怎么用反射做序列化：
         *    1. 首次序列化某类：反射遍历字段，建立"字段→序列化器"映射（缓存）
         *    2. 序列化：遍历字段取值，按类型转 JSON（字符串加引号、数字直接写、对象递归）
         *    3. 反序列化：反射创建实例，按字段从 JSON 取值 set 回去
         *
         * 为什么用反射？
         *    库不知道用户的类结构，反射是唯一通用的方式。
         *
         * 优化：
         *    - 缓存 Field/Method（避免每次反射查找）
         *    - 字节码增强（ASM/CGLIB）替代反射，更快（Jackson Afterburner 模块）
         *    - 编译期生成（注解处理器，如 Gson 的 @AutoValue、Record）
         *
         * 本示例简化：
         *    - 不处理嵌套对象、数组、集合、null
         *    - 不处理循环引用
         *    - 不处理字段名转 JSON 名（驼峰转下划线等）
         *    真实库这些都有，且性能优化完善。
         *
         * ⚠️ 陷阱：
         *    - static 字段（不属实例状态）应排除
         *    - transient 字段应排除（序列化语义）
         *    - getDeclaredFields 顺序不保证（JVM 决定）
         *
         * 💡 现代 Java 用 Record（JDK 16+）替代部分 POJO 序列化，编译期生成访问器。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ==================== 练习6 辅助 ====================
    static class Point {
        int x; int y; String name;
    }

    static String toJson(Object obj) throws IllegalAccessException {
        StringBuilder sb = new StringBuilder("{");
        Field[] fields = obj.getClass().getDeclaredFields();
        for (int i = 0; i < fields.length; i++) {
            fields[i].setAccessible(true);
            sb.append("\"").append(fields[i].getName()).append("\":");
            Object val = fields[i].get(obj);
            if (val instanceof String) sb.append("\"").append(val).append("\"");
            else sb.append(val);   // 数字等
            if (i < fields.length - 1) sb.append(", ");
        }
        return sb.append("}").toString();
    }
}
