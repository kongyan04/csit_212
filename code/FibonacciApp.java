public class FibonacciApp {
    public static void main(String[] args) {
        int n = 10;

        System.out.println("Fibonacci App");
        System.out.println("Fixed n = " + n);
        System.out.println("F(" + n + ") = " + fibonacci(n));
    }

    private static int fibonacci(int n) {
        if (n <= 1) {
            return n;
        }

        int previous = 0;
        int current = 1;

        for (int i = 2; i <= n; i++) {
            int next = previous + current;
            previous = current;
            current = next;
        }

        return current;
    }
}
