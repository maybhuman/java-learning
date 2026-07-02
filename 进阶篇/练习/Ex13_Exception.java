/**
 * 练习13：异常处理
 *
 * 难度：★★★☆☆
 * 预计用时：50分钟
 */

// 自定义异常：余额不足
class InsufficientBalanceException extends Exception {
    // TODO: 实现构造方法
}

// 自定义异常：用户未找到
class UserNotFoundException extends RuntimeException {
    // TODO: 实现构造方法
}

public class Ex13_Exception {

    public static void main(String[] args) {

        // ==================== 练习1：try-catch-finally ====================
        System.out.println("========== 练习1 ==========");

        // TODO: 捕获并处理以下异常
        try {
            int result = 10 / 0;  // ArithmeticException
        } catch (ArithmeticException e) {
            // TODO: 打印异常信息
        } finally {
            // TODO: 无论是否异常都执行
        }


        // ==================== 练习2：多异常捕获 ====================
        System.out.println("\n========== 练习2 ==========");

        // TODO: 捕获多种异常
        String str = null;
        int[] arr = {1, 2, 3};

        try {
            System.out.println(str.length());  // NullPointerException
            System.out.println(arr[10]);       // ArrayIndexOutOfBoundsException
        } catch (NullPointerException e) {
            // TODO: 处理空指针异常
        } catch (ArrayIndexOutOfBoundsException e) {
            // TODO: 处理数组越界
        } catch (Exception e) {
            // TODO: 处理其他异常
        }


        // ==================== 练习3：自定义异常 ====================
        System.out.println("\n========== 练习3 ==========");

        // TODO: 实现银行转账方法
        // public static void transfer(double balance, double amount)
        //     throws InsufficientBalanceException {
        //     if (amount > balance) {
        //         throw new InsufficientBalanceException("余额不足");
        //     }
        //     // 执行转账
        // }

        // TODO: 调用并捕获异常


        // ==================== 练习4：异常链 ====================
        System.out.println("\n========== 练习4 ==========");

        // TODO: 演示异常链
        // 方法1抛出异常，方法2捕获并包装后再抛出


        // ==================== 练习5：try-with-resources ====================
        System.out.println("\n========== 练习5 ==========");

        // TODO: 使用 try-with-resources 读取文件
        // try (BufferedReader reader = new BufferedReader(new FileReader("test.txt"))) {
        //     String line = reader.readLine();
        // }


        // ==================== 练习6：综合 - 用户注册系统 ====================
        System.out.println("\n========== 练习6 ==========");

        // TODO: 实现用户注册
        // - 用户名不能为空（抛出 IllegalArgumentException）
        // - 密码长度必须>=6（抛出自定义异常）
        // - 邮箱格式必须正确（抛出自定义异常）
        // - 捕获所有异常并打印友好的错误信息


        System.out.println("\n完成后查看 答案/Sol13.java");
    }
}
