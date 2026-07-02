/**
 * 练习4：数组 - 答案与讲解
 */
import java.util.Arrays;

public class Sol04_Arrays {
    public static void main(String[] args) {
        // 练习1：创建数组并求和、最大值、最小值
        int[] arr = new int[10];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = i + 1;
        }
        System.out.println("数组：" + Arrays.toString(arr));

        int sum = 0, max = arr[0], min = arr[0];
        for (int num : arr) {
            sum += num;
            if (num > max) max = num;
            if (num < min) min = num;
        }
        System.out.println("总和：" + sum + " 最大值：" + max + " 最小值：" + min);

        // 练习2：排序和查找
        int[] nums = {5, 2, 8, 1, 9, 3, 7, 4, 6};
        Arrays.sort(nums);
        System.out.println("排序后：" + Arrays.toString(nums));
        int index = Arrays.binarySearch(nums, 7);
        System.out.println("7的索引：" + index);

        // 练习3：矩阵转置
        int[][] matrix = {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}};
        System.out.println("主对角线和：" + (matrix[0][0] + matrix[1][1] + matrix[2][2]));

        // 练习4：数组反转
        int[] data = {1, 2, 3, 4, 5};
        for (int i = 0, j = data.length - 1; i < j; i++, j--) {
            int temp = data[i];
            data[i] = data[j];
            data[j] = temp;
        }
        System.out.println("反转后：" + Arrays.toString(data));
    }
}
