/**
 * 答案与讲解：多态
 * 多态三要素：继承 + 重写 + 父类引用指向子类对象
 */
abstract class Shape2 {
    public abstract double area();
    public void display() { System.out.println("面积：" + area()); }
}
class Circle2 extends Shape2 {
    private double r;
    public Circle2(double r) { this.r = r; }
    @Override public double area() { return Math.PI * r * r; }
}
class Rect2 extends Shape2 {
    private double w, h;
    public Rect2(double w, double h) { this.w = w; this.h = h; }
    @Override public double area() { return w * h; }
}
public class Sol08 {
    public static void main(String[] args) {
        // 父类引用指向子类对象 = 向上转型
        Shape2 s1 = new Circle2(5);
        Shape2 s2 = new Rect2(3, 4);
        s1.display();  // 动态绑定，调用Circle2的area()
        s2.display();  // 动态绑定，调用Rect2的area()

        // 向下转型
        if (s1 instanceof Circle2) {
            Circle2 c = (Circle2) s1;
            System.out.println("半径5的圆");
        }
        // 讲解：多态让代码更灵活，新增形状只需新增子类，无需改原有代码
    }
}
