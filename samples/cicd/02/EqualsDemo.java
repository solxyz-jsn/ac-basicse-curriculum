import java.util.Scanner;

/** テストが通っても、本番で動かない「==」 */
public class EqualsDemo {
    static boolean isIsland(String area) { return area == "離島"; }

    public static void main(String[] args) {
        System.out.println("テストの書き方(プログラムに書いた文字): " + isIsland("離島"));
        System.out.println("本番(外から読んだ文字):                 " + isIsland(new Scanner("離島").next()));
    }
}
