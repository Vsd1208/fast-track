import java.util.*;

class InfixtoPostfixConverter {
    private Stack<Character> stack;
    private StringBuilder postfix;
    private Map<Character, Integer> precedence;

    private String infixToPostfix(String infix) {
        postfix.setLength(0); // clear previous result
        initializePrecedence();

        for (char ch : infix.toCharArray()) {
            if (Character.isWhitespace(ch))
                continue;

            if (Character.isLetterOrDigit(ch)) {
                postfix.append(ch);
            }
            else if (ch == '(') {
                stack.push(ch);
            }
            else if (ch == ')') {
                while (!stack.isEmpty() && stack.peek() != '(') {
                    postfix.append(stack.pop());
                }
                if (stack.isEmpty()) { // mismatched parenthesis
                    return "ERROR";
                }
                stack.pop(); // remove '('
            }
            else if (precedence.containsKey(ch)) {
                while (!stack.isEmpty() && stack.peek() != '(' &&
                        precedence.get(ch) <= precedence.get(stack.peek())) {
                    postfix.append(stack.pop());
                }
                stack.push(ch);
            }
            else {
                return "ERROR"; // invalid character
            }
        }

        while (!stack.isEmpty()) {
            if (stack.peek() == '(') return "ERROR"; // mismatched
            postfix.append(stack.pop());
        }

        return postfix.toString();
    }

    void initializePrecedence() {
        precedence.put('+', 1);
        precedence.put('-', 1);
        precedence.put('*', 2);
        precedence.put('/', 2);
        precedence.put('%', 2);
        precedence.put('^', 3);
    }

    public InfixtoPostfixConverter() {
        stack = new Stack<>();
        postfix = new StringBuilder();
        precedence = new HashMap<>();
    }

    static int evaluatePostfix(String postfix, Map<Character, Integer> vars) {
        Stack<Integer> stack = new Stack<>();

        for (int i = 0; i < postfix.length(); i++) {
            char ch = postfix.charAt(i);
            if (Character.isWhitespace(ch))
                continue;

            if (Character.isDigit(ch)) {
                stack.push(ch - '0');
            }
            else if (Character.isLetter(ch)) {
                if (!vars.containsKey(ch)) return Integer.MIN_VALUE;
                stack.push(vars.get(ch));
            }
            else {
                if (stack.size() < 2) return Integer.MIN_VALUE;
                int b = stack.pop();
                int a = stack.pop();
                int res = 0;
                switch (ch) {
                    case '+': res = a + b; break;
                    case '-': res = a - b; break;
                    case '*': res = a * b; break;
                    case '/': if (b == 0) return Integer.MIN_VALUE; res = a / b; break;
                    case '%': if (b == 0) return Integer.MIN_VALUE; res = a % b; break;
                    case '^': res = (int)Math.pow(a, b); break;
                }
                stack.push(res);
            }
        }

        if (stack.size() != 1) return Integer.MIN_VALUE;
        return stack.pop();
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        InfixtoPostfixConverter converter = new InfixtoPostfixConverter();

        System.out.print("Enter Infix Expression: ");
        String infixExpression = sc.nextLine();

        String postfix = converter.infixToPostfix(infixExpression);
        if (postfix.equals("ERROR")) {
            System.out.println("ERROR");
            return;
        }

        System.out.println("Postfix Expression: " + postfix);

        Map<Character, Integer> vars = new HashMap<>();
        vars.put('x', 5);
        vars.put('y', 3);
        vars.put('z', 2);

        int result = evaluatePostfix(postfix, vars);

        if (result == Integer.MIN_VALUE)
            System.out.println("ERROR");
        else
            System.out.println("Result: " + result);
    }
}