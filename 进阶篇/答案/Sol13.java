/**
 * 答案与详细讲解：异常处理
 *
 * 本文件包含：
 * - 所有练习的标准答案
 * - 详细的逐行注释讲解（含"为什么"）
 * - 多种解法对比
 * - 常见错误分析
 * - 扩展知识点
 *
 * 建议：先独立完成练习，再查看本答案
 */

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.regex.Pattern;

// ==================== 自定义异常 ====================

/**
 * 受检异常：余额不足
 * 继承 Exception → 调用方必须处理（try-catch 或 throws）
 */
class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String msg) {
        super(msg);          // 调用父类构造，设置异常消息
    }
}

/**
 * 非受检异常：用户未找到
 * 继承 RuntimeException → 调用方不强制处理
 */
class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String msg) {
        super(msg);
    }
    public UserNotFoundException(String msg, Throwable cause) {   // 支持异常链
        super(msg, cause);
    }
}

/**
 * 非受检异常：密码太短
 */
class WeakPasswordException extends RuntimeException {
    public WeakPasswordException(String msg) {
        super(msg);
    }
}

public class Sol13 {

    public static void main(String[] args) {

        // ==================== 练习1：try-catch-finally ====================
        System.out.println("========== 练习1 ==========");

        try {
            int result = 10 / 0;          // 抛出 ArithmeticException: / by zero
            System.out.println("这行不会执行");  // 异常后的代码不执行
        } catch (ArithmeticException e) {
            System.out.println("捕获到异常: " + e.getMessage());   // / by zero
        } finally {
            System.out.println("finally 总会执行");   // 即使 return 也会先执行 finally
        }

        /*
         * 📚 知识点讲解：
         *
         * 1. try-catch-finally 执行顺序：
         *    - try 正常 → 跳过 catch → 执行 finally
         *    - try 异常 → 匹配的 catch 执行 → 执行 finally
         *    - finally 无论是否异常都会执行（除非 System.exit 或 JVM 崩溃）
         *
         * 2. 异常后的代码不执行：
         *    try 块中异常点之后的代码不会执行，直接跳到 catch。
         *    但 try 块外、catch 之后的代码会继续执行（程序不会终止）。
         *
         * 3. getMessage() vs printStackTrace()：
         *    - getMessage()：异常的详细消息字符串
         *    - printStackTrace()：打印异常类型+消息+调用栈（调试用）
         *    - getStackTrace()：返回 StackTraceElement[]，可程序化处理
         *
         * ⚠️ 常见错误：
         *    catch (Exception e) { }  // 空捕获：吞掉异常，问题被掩盖，调试困难
         *    应至少 log 或重新抛出。
         */


        // ==================== 练习2：多异常捕获 ====================
        System.out.println("\n========== 练习2 ==========");

        String str = null;
        int[] arr = {1, 2, 3};

        try {
            System.out.println(str.length());   // NullPointerException
            // System.out.println(arr[10]);     // 不会执行（上一行已抛异常）
        } catch (NullPointerException e) {
            System.out.println("空指针异常: " + e.getMessage());
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("数组越界: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("其他异常: " + e.getMessage());
        }

        // JDK 7+ 多类型 catch（一个 catch 处理多种异常）
        try {
            if (str == null) throw new NullPointerException();
            System.out.println(arr[10]);
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            System.out.println("多类型 catch: " + e.getClass().getSimpleName());
        }

        /*
         * 📚 多异常捕获：
         *
         * 1. catch 顺序：子类异常必须在父类异常之前！
         *    catch (NullPointerException) ... catch (Exception) ...  // ✅
         *    catch (Exception) ... catch (NullPointerException) ...  // ❌ 编译错误（父类先匹配，后面不可达）
         *
         * 2. try 中一行抛异常后，后续行不执行，只进第一个匹配的 catch。
         *
         * 3. JDK 7+ multi-catch：catch (A | B e) 用 | 合并，e 是 final 的。
         *    注意：合并的异常不能有父子关系（否则编译错误，因为父类已能匹配子类）。
         *
         * ⚠️ 陷阱：catch 顺序错误导致编译错误；空 catch 吞异常。
         */


        // ==================== 练习3：自定义异常 ====================
        System.out.println("\n========== 练习3 ==========");

        try {
            transfer(100, 200);        // 余额100，转200 → 余额不足
            System.out.println("转账成功");  // 不会执行
        } catch (InsufficientBalanceException e) {
            System.out.println("转账失败: " + e.getMessage());
        }

        /*
         * 📚 自定义异常：
         *
         * 1. 继承 Exception → 受检异常（Checked Exception）
         *    调用方必须 try-catch 或 throws 声明，编译器强制处理。
         *    适合"可恢复、调用方应处理"的业务异常（如余额不足、文件不存在）。
         *
         * 2. 继承 RuntimeException → 非受检异常（Unchecked Exception）
         *    调用方不强制处理。
         *    适合"编程错误、一般不恢复"的异常（如空指针、参数非法）。
         *
         * 3. 构造方法调用 super(msg)：
         *    把消息传给 Throwable，之后用 getMessage() 取回。
         *    也可调用 super(msg, cause) 传递原因（异常链）。
         *
         * 💡 设计原则：
         *    - 受检异常要慎用，过多会污染方法签名
         *    - 业务可恢复异常用受检；编程错误用非受检
         *    - 自定义异常类名以 Exception 结尾，语义清晰
         */


        // ==================== 练习4：异常链 ====================
        System.out.println("\n========== 练习4 ==========");

        try {
            registerUser("");   // 用户名为空
        } catch (UserNotFoundException e) {
            System.out.println("捕获到: " + e.getMessage());
            System.out.println("原始原因: " + e.getCause());   // 拿到被包装的原始异常
        }

        /*
         * 📚 异常链（Exception Chaining）：
         *
         * 场景：底层抛 SQLException，上层不想暴露细节，包装成业务异常抛出，
         *       但要保留原始异常供排查。
         *
         * 用法：
         *    catch (SQLException e) {
         *        throw new UserNotFoundException("用户查询失败", e);   // 第二参数 = cause
         *    }
         *
         * 或手动：
         *    UserNotFoundException ex = new UserNotFoundException("...");
         *    ex.initCause(originalException);
         *    throw ex;
         *
         * 取原因：e.getCause() 返回被包装的原始 Throwable。
         * printStackTrace() 会打印 "Caused by: ..." 链。
         *
         * ⚠️ 误区：catch 后 throw new XxxException("msg") 但不传 cause，
         *    原始异常栈丢失，排查困难。务必传 cause。
         */


        // ==================== 练习5：try-with-resources ====================
        System.out.println("\n========== 练习5 ==========");

        // 演示：读取一个可能不存在的文件（用 try-with-resources 自动关闭）
        try (BufferedReader reader = new BufferedReader(new FileReader("not_exist.txt"))) {
            System.out.println(reader.readLine());
        } catch (IOException e) {
            System.out.println("文件读取异常(预期): " + e.getClass().getSimpleName());
        }

        /*
         * 📚 try-with-resources（JDK 7+）：
         *
         * 1. 语法：try (资源声明) { ... }，资源必须实现 AutoCloseable 接口。
         * 2. 无论是否异常，资源都会自动 close()，无需手写 finally。
         * 3. 可声明多个资源（分号分隔），按声明逆序关闭。
         *
         * 对比传统 try-finally：
         *    BufferedReader reader = null;
         *    try {
         *        reader = new BufferedReader(new FileReader(f));
         *        ...
         *    } finally {
         *        if (reader != null) reader.close();   // close 本身也可能抛异常，代码冗长
         *    }
         *
         * try-with-resources 更简洁、更安全，不会漏关资源，也不会掩盖 try 中的异常。
         *
         * ⚠️ 资源关闭异常：如果 try 块和 close 都抛异常，
         *    close 的异常会被 addSuppressed 挂到 try 异常上（getSuppressed 取），
         *    主异常不被掩盖——这是 try-with-resources 相比 finally 的另一优势。
         */


        // ==================== 练习6：综合 - 用户注册系统 ====================
        System.out.println("\n========== 练习6 ==========");

        // 测试各种非法输入
        testRegister("");              // 用户名空
        testRegister("alice");         // 密码短
        testRegister("bob");           // 邮箱错
        testRegister("charlie");       // 成功

        /*
         * 📚 综合应用要点：
         *
         * 1. 分层异常：参数校验用 IllegalArgumentException（非受检，编程错误）；
         *    业务规则用自定义异常。
         *
         * 2. 统一处理：在边界层（如 Controller）统一 catch，转成友好响应。
         *
         * 3. 异常信息要面向用户（友好）和开发者（可排查）兼顾：
         *    - 给用户：简短可读消息
         *    - 给开发：log 完整栈 + cause
         *
         * 4. 邮箱校验：用 Pattern 正则，编译一次复用（性能）。
         *
         * ⚠️ 常见反模式：
         *    - 用异常控制流程（如循环里靠异常判断结束）—— 性能差，可读性差
         *    - catch Exception 吞掉所有 —— 掩盖 bug
         *    - finally 里 return —— 会丢弃 try 里的异常和返回值
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ==================== 练习3 方法 ====================

    /** 转账：余额不足抛受检异常，调用方必须处理 */
    static void transfer(double balance, double amount) throws InsufficientBalanceException {
        if (amount > balance) {
            throw new InsufficientBalanceException("余额不足: 余额=" + balance + ", 转账=" + amount);
        }
        System.out.println("成功转账 " + amount);
    }

    // ==================== 练习4 方法（异常链示例） ====================

    /** 模拟：底层查用户抛异常，上层包装成业务异常 */
    static void registerUser(String username) throws UserNotFoundException {
        try {
            findUserInDb(username);   // 底层可能抛异常
        } catch (RuntimeException e) {
            // 异常链：包装原始异常，保留 cause
            throw new UserNotFoundException("用户 [" + username + "] 查询失败", e);
        }
    }

    static void findUserInDb(String username) {
        if (username == null || username.isEmpty()) {
            throw new RuntimeException("数据库连接超时");   // 模拟底层异常
        }
        System.out.println("查询用户: " + username);
    }

    // ==================== 练习6 方法 ====================

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");

    static void register(String username, String password, String email) {
        // 参数校验：非受检异常（编程错误）
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (password == null || password.length() < 6) {
            throw new WeakPasswordException("密码长度必须>=6");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("邮箱格式不正确: " + email);
        }
        System.out.println("注册成功: " + username + " / " + email);
    }

    /** 统一捕获并打印友好信息 */
    static void testRegister(String username) {
        try {
            // 根据 username 给不同测试数据
            String pwd = username.isEmpty() ? "" : (username.equals("alice") ? "123" : "password123");
            String email = username.equals("bob") ? "bad-email" : username + "@example.com";
            register(username, pwd, email);
        } catch (IllegalArgumentException | WeakPasswordException e) {
            System.out.println("注册失败[" + username + "]: " + e.getMessage());
        }
    }
}
