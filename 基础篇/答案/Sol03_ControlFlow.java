/**
 * 答案与详细讲解：控制流
 */
public class Sol03_ControlFlow {
    public static void main(String[] args) {
        // ==================== 练习1：if-else ====================
        System.out.println("========== 练习1答案 ==========");

        int score = 85;
        char grade;

        if (score >= 90) {
            grade = 'A';
        } else if (score >= 80) {
            grade = 'B';
        } else if (score >= 70) {
            grade = 'C';
        } else if (score >= 60) {
            grade = 'D';
        } else {
            grade = 'F';
        }

        System.out.println("成绩: " + score + ", 等级: " + grade);

        // ==================== 练习2：switch ====================
        System.out.println("\n========== 练习2答案 ==========");

        int month = 3;
        int days;

        switch (month) {
            case 1: case 3: case 5: case 7: case 8: case 10: case 12:
                days = 31;
                break;
            case 4: case 6: case 9: case 11:
                days = 30;
                break;
            case 2:
                days = 28;
                break;
            default:
                days = 0;
        }

        System.out.println(month + "月有" + days + "天");

        // ==================== 练习3：for循环 ====================
        System.out.println("\n========== 练习3答案 ==========");

        // 九九乘法表
        for (int i = 1; i <= 9; i++) {
            for (int j = 1; j <= i; j++) {
                System.out.print(j + "*" + i + "=" + (i*j) + "\t");
            }
            System.out.println();
        }

        // ==================== 练习4：while循环 ====================
        System.out.println("\n========== 练习4答案 ==========");

        // 猜数字游戏
        int target = 50;
        int guess = 1;
        int attempts = 0;

        while (guess != target) {
            attempts++;
            if (guess < target) {
                guess += 10;
            } else {
                guess -= 5;
            }
        }
        System.out.println("猜中了！尝试次数: " + attempts);

        // ==================== 练习5：break和continue ====================
        System.out.println("\n========== 练习5答案 ==========");

        // 找质数
        for (int i = 2; i <= 100; i++) {
            boolean isPrime = true;
            for (int j = 2; j <= Math.sqrt(i); j++) {
                if (i % j == 0) {
                    isPrime = false;
                    break;
                }
            }
            if (isPrime) {
                System.out.print(i + " ");
            }
        }
        System.out.println();

        // ==================== 练习6：综合 - 打印图案 ====================
        System.out.println("\n========== 练习6答案 ==========");

        int n = 5;
        // 金字塔
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= n - i; j++) {
                System.out.print(" ");
            }
            for (int j = 1; j <= 2 * i - 1; j++) {
                System.out.print("*");
            }
            System.out.println();
        }
    }
}
