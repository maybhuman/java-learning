/**
 * 答案与详细讲解：注解
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.HashMap;
import java.util.Map;

public class Sol31 {

    // ==================== 练习1：内置注解演示类 ====================
    static class Demo1 {
        @Override
        public String toString() { return "Demo1"; }   // 正确重写

        @Deprecated
        public void oldMethod() { System.out.println("旧方法"); }

        @SuppressWarnings("deprecation")
        public void useOld() { oldMethod(); }   // 抑制 deprecation 警告
    }

    // ==================== 练习2 自定义注解 ====================
    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @interface MyTest {
        String value() default "";
        int timeout() default 0;
        String[] tags() default {};
    }

    // ==================== 练习3/4 @Route ====================
    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @interface Route { String path(); }

    static class UserController {
        @Route(path = "/api/users")
        public void listUsers() { System.out.println("列出用户"); }
        @Route(path = "/api/users/create")
        public void createUser() { System.out.println("创建用户"); }
        public void helper() { }   // 无注解
    }

    // ==================== 练习5 @Log ====================
    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @interface Log { String value(); }

    static class LogDemo {
        @Log("操作日志")
        public void op1() {}
        @Log(value = "操作日志")
        public void op2() {}
        @MyTest(value = "case1", timeout = 100)
        public void testCase() {}
    }

    // ==================== 练习6 @TestCase ====================
    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @interface TestCase {}

    static class Calculator {
        public int add(int a, int b) { return a + b; }
        public int sub(int a, int b) { return a - b; }

        @TestCase
        public void testAdd() {
            assert add(2, 3) == 5 : "add 失败";
            System.out.println("  testAdd 通过");
        }
        @TestCase
        public void testSub() {
            assert sub(5, 2) == 3 : "sub 失败";
            System.out.println("  testSub 通过");
        }
        @TestCase
        public void testFail() {
            assert add(2, 3) == 6 : "故意失败";
        }
    }

    public static void main(String[] args) throws Exception {

        // ==================== 练习1 ====================
        System.out.println("========== 练习1 ==========");
        Demo1 d = new Demo1();
        System.out.println(d.toString());   // Demo1
        d.useOld();

        /*
         * 📚 内置注解：
         *
         * @Override：标记重写父类/接口方法。
         *    作用：编译器检查方法签名是否真的重写（如拼错方法名/参数，编译报错）。
         *    不加会怎样：编译能过，但若是拼写错误（如 tostring 而非 toString），
         *    实际是定义新方法而非重写，bug 难发现。@Override 让编译器帮你抓。
         *
         * @Deprecated：标记过时。
         *    作用：调用时编译器警告（划线提示），引导用新方法。
         *    配 @Deprecated 的 javadoc 说明替代方案。
         *
         * @SuppressWarnings("xxx")：抑制指定警告。
         *    常见：deprecation（用过时）、unchecked（泛型原始类型）、rawtypes、unused。
         *    原则：尽量消除警告根源，无法消除才抑制（缩小范围，加注释说明）。
         *
         * @FunctionalInterface：标记函数式接口（仅一个抽象方法），
         *    编译器校验，便于 Lambda。
         *
         * 这些都是 SOURCE 级（@Override 是 SOURCE，编译后丢弃），
         *    只在编译期起作用，运行时反射读不到。
         */


        // ==================== 练习2 ====================
        System.out.println("\n========== 练习2 ==========");
        Class<?> clazz = MyTestClass.class;
        for (Method m : clazz.getDeclaredMethods()) {
            MyTest t = m.getAnnotation(MyTest.class);
            if (t != null) {
                System.out.println(m.getName() + ": value=" + t.value() + ", timeout=" + t.timeout()
                        + ", tags=" + java.util.Arrays.toString(t.tags()));
            }
        }

        /*
         * 📚 自定义注解 + 元注解：
         *
         * 定义：@interface 声明，元素用"无参方法"语法。
         *    元素类型：基本类型、String、Class、枚举、注解、数组。
         *    default 提供默认值；无 default 必须填。
         *
         * 元注解（注解的注解）：
         *    @Target：能标注位置（METHOD/TYPE/FIELD/...），限制使用范围。
         *    @Retention：保留策略。
         *       - SOURCE：编译丢弃（@Override）
         *       - CLASS：默认，class 文件有但运行时不可见
         *       - RUNTIME：运行时反射可见（框架注解必须）
         *    @Documented：进 Javadoc
         *    @Inherited：子类继承（仅类，不适用接口）
         *
         * 本例 @MyTest 是 RUNTIME，能反射读取 value/timeout/tags。
         *
         * ⚠️ 注意：
         *    - 运行时反射读取必须 @Retention(RUNTIME)，否则 getAnnotation 返回 null。
         *    - 注解元素不能是 null（编译错误），用空数组/空串模拟。
         *    - 注解元素是方法形式，调用时用 t.value() 而非 t.value。
         */


        // ==================== 练习3 ====================
        System.out.println("\n========== 练习3 ==========");
        Method m = UserController.class.getMethod("listUsers");
        if (m.isAnnotationPresent(Route.class)) {
            Route r = m.getAnnotation(Route.class);
            System.out.println("listUsers 路由: " + r.path());   // /api/users
        }

        /*
         * 📚 运行时反射读注解：
         *
         * isAnnotationPresent(注解.class)：判断是否有该注解。
         * getAnnotation(注解.class)：取注解实例（有则返回，无则 null）。
         * getAnnotations()：取所有注解。
         *
         * AnnotatedElement 接口（Class/Method/Field/Package 都实现）有这些方法。
         *
         * 前提：注解必须是 @Retention(RUNTIME)。
         *    SOURCE/CLASS 的注解编译后或运行时不存在，反射读不到。
         *
         * 应用：
         *    - Spring @RequestMapping：扫描 Controller 方法，建 path→method 映射。
         *    - JUnit @Test：扫描测试方法运行。
         *    - 自定义校验注解：@NotNull @Size 反射校验字段。
         *
         * 💡 这就是"声明式编程"：标注即可配置，框架扫描执行。
         *    注解是元数据，反射是读取机制，框架逻辑是执行器。
         */


        // ==================== 练习4：路由扫描 ====================
        System.out.println("\n========== 练习4 ==========");
        Map<String, Method> routes = new HashMap<>();
        for (Method method : UserController.class.getDeclaredMethods()) {
            Route r = method.getAnnotation(Route.class);
            if (r != null) {
                routes.put(r.path(), method);
                System.out.println("注册路由: " + r.path() + " → " + method.getName());
            }
        }
        // 模拟请求分发
        String request = "/api/users";
        Method handler = routes.get(request);
        if (handler != null) {
            System.out.println("处理请求 " + request + ":");
            handler.invoke(new UserController());
        }

        /*
         * 📚 模拟路由扫描（Spring MVC 雏形）：
         *
         * 1. 启动时扫描 Controller 类的所有方法。
         * 2. 读 @Route 注解，建 path → Method 映射（路由表）。
         * 3. 请求来时按 path 查路由表，反射 invoke 对应方法。
         *
         * Spring MVC 的 DispatcherServlet 正是这样：
         *    - 扫描 @Controller + @RequestMapping
         *    - 建路径映射
         *    - 请求匹配路径 → 反射调 Controller 方法 → 返回视图/JSON
         *
         * 本例简化：
         *    - 无参数绑定（Spring 用 HandlerMethodArgumentResolver）
         *    - 无拦截器/异常处理
         *    - 无路径变量（/users/{id}）
         *    但核心机制一致：注解 + 反射 + 路由表。
         *
         * 💡 这揭示了框架的本质：约定（注解）+ 反射 + 注册表。
         *    理解后看任何框架源码都通了。
         *
         * ⚠️ 性能：启动时扫描一次建表，运行时 O(1) 查找，避免每次反射。
         *    Spring 用 RequestMappingHandlerMapping 缓存。
         */


        // ==================== 练习5 ====================
        System.out.println("\n========== 练习5 ==========");
        Method op1 = LogDemo.class.getMethod("op1");
        Method op2 = LogDemo.class.getMethod("op2");
        Log l1 = op1.getAnnotation(Log.class);
        Log l2 = op2.getAnnotation(Log.class);
        System.out.println("@Log(\"操作日志\"): " + l1.value());
        System.out.println("@Log(value=\"操作日志\"): " + l2.value());
        System.out.println("两者等价? " + l1.value().equals(l2.value()));   // true

        // 默认值
        Method tc = LogDemo.class.getMethod("testCase");
        MyTest mt = tc.getAnnotation(MyTest.class);
        System.out.println("@MyTest value=" + mt.value() + " timeout=" + mt.timeout());

        /*
         * 📚 注解 value 元素与默认值：
         *
         * value 的特殊性：
         *    当注解只有一个元素且名为 value 时，可省略 "value="：
         *    @Log("操作日志") ≡ @Log(value="操作日志")
         *    语法糖，简化单参数注解。
         *
         * 多元素时必须显式：
         *    @MyTest(value="x", timeout=100)（value 可省，但 timeout 必须写名）
         *    @MyTest("x") timeout 用默认 0。
         *
         * 默认值：
         *    有 default 的元素可不填，取默认值。
         *    @MyTest value default ""，timeout default 0。
         *    本例 testCase 没填 timeout，读出 0。
         *
         * ⚠️ 注意：
         *    - 注解元素不能为 null（不同于普通字段）。
         *    - 数组元素单值时可省括号：@MyTest(tags="a") ≡ @MyTest(tags={"a"})。
         *    - 注解一旦编译，值固定（不能运行时改）。
         *
         * 💡 经典用法：@RequestMapping("/users")、@Test(timeout=1000)、@Value("${db.url}")。
         */


        // ==================== 练习6：测试运行器 ====================
        System.out.println("\n========== 练习6 ==========");
        runTests(Calculator.class);

        /*
         * 📚 简易 @Test 运行器（JUnit 雏形）：
         *
         * runTests(Class)：
         * 1. getDeclaredMethods 扫描所有方法。
         * 2. isAnnotationPresent(@TestCase) 过滤测试方法。
         * 3. 反射 invoke 执行（无参方法，传实例）。
         * 4. 捕获异常统计通过/失败。
         *
         * JUnit 怎么用注解运行测试：
         *    - @Test 标记测试方法（RUNTIME）。
         *    - 启动时反射扫描测试类的方法。
         *    - 对每个 @Test 方法：创建实例 → invoke → 捕获断言异常。
         *    - @Before/@After：每个测试前后执行（生命周期注解）。
         *    - @ParameterizedTest：参数化测试。
         *
         * 本例简化：
         *    - 用 assert（需 -ea 启用断言；生产测试用 JUnit Assertions）。
         *    - 无 @Before/@After 生命周期。
         *    - 无参数化。
         *    但核心：注解标记 + 反射执行 + 结果统计，与 JUnit 一致。
         *
         * 声明式测试的价值：
         *    - 测试方法只需标注 @TestCase，无需手动调用。
         *    - 运行器自动发现并执行，新增测试零配置。
         *    - 这就是"约定优于配置"。
         *
         * ⚠️ 注意：
         *    - assert 默认禁用（需 -ea），生产用 JUnit Assertions.assertEquals。
         *    - 反射调实例方法需传实例（new Calculator()）。
         *    - 测试方法异常即失败，捕获 InvocationTargetException 取真实异常。
         *
         * 💡 扩展：测试框架还支持：
         *    - @Disabled 跳过、@RepeatedTest 重复、@DisplayName 名称
         *    - 断言库（JUnit5 Assertions、AssertJ、Hamcrest）
         *    - Mock（Mockito）见企业开发篇 52 课。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ==================== 练习6 runTests ====================
    static void runTests(Class<?> testClass) throws Exception {
        int passed = 0, failed = 0;
        Object instance = testClass.getDeclaredConstructor().newInstance();
        for (Method m : testClass.getDeclaredMethods()) {
            if (m.isAnnotationPresent(TestCase.class)) {
                try {
                    m.invoke(instance);
                    passed++;
                } catch (InvocationTargetException e) {
                    failed++;
                    System.out.println("  " + m.getName() + " 失败: " + e.getCause());
                }
            }
        }
        System.out.println("测试报告: 通过 " + passed + ", 失败 " + failed);
    }

    // 练习2 的承载类
    static class MyTestClass {
        @MyTest(value = "case1", timeout = 100, tags = {"fast", "unit"})
        public void m1() {}
        @MyTest("case2")
        public void m2() {}
    }
}
