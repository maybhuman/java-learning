/**
 * 练习5：方法 - 答案与讲解
 */
public class Sol05_Methods {
    public static void main(String[] args) {
        // 1. 最大值
        System.out.println("max(3, 7) = " + max(3, 7));

        // 2. 质数判断
        System.out.println("7是质数？" + isPrime(7));
        System.out.println("8是质数？" + isPrime(8));

        // 3. 递归阶乘
        System.out.println("5! = " + factorial(5));

        // 4. 斐波那契
        System.out.println("fib(10) = " + fibonacci(10));

        // 5. 可变参数求和
        System.out.println("sum = " + sum(1, 2, 3, 4, 5));

        // 6. 最大公约数
        System.out.println("gcd(12, 18) = " + gcd(12, 18));
    }

    static int max(int a, int b) {
        return a > b ? a : b;
    }

    static boolean isPrime(int n) {
        if (n < 2) return false;
        for (int i = 2; i <= Math.sqrt(n); i++) {
            if (n % i == 0) return false;
        }
        return true;
    }

    static int factorial(int n) {
        if (n <= 1) return 1;
        return n * factorial(n - 1);
    }

    static int fibonacci(int n) {
        if (n <= 2) return 1;
        return fibonacci(n - 1) + fibonacci(n - 2);
    }

    static int sum(int... nums) {
        int total = 0;
        for (int num : nums) total += num;
        return total;
    }

    static int gcd(int a, int b) {
        return b == 0 ? a : gcd(b, a % b);
    }
}
