import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ScientificCalculatorFX extends Application {

    private TextField display = new TextField();
    private StringBuilder input = new StringBuilder();

    @Override
    public void start(Stage stage) {
        stage.setTitle("Scientific Calculator (JavaFX)");

        // Display setup
        display.setEditable(false);
        display.setAlignment(Pos.CENTER_RIGHT);
        display.setStyle("-fx-font-size: 20px; -fx-background-color: #f8f8f8;");

        // Buttons layout
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setPadding(new Insets(10));
        grid.setHgap(8);
        grid.setVgap(8);

        String[][] buttons = {
                {"7", "8", "9", "/", "sin"},
                {"4", "5", "6", "*", "cos"},
                {"1", "2", "3", "-", "tan"},
                {"0", ".", "=", "+", "sqrt"},
                {"(", ")", "log", "pow", "C"},
                {"π", "e", "DEL"}
        };

        for (int i = 0; i < buttons.length; i++) {
            for (int j = 0; j < buttons[i].length; j++) {
                String text = buttons[i][j];
                Button btn = new Button(text);
                btn.setPrefSize(80, 50);
                btn.setStyle("-fx-font-size: 16px; -fx-background-radius: 8px;");
                btn.setOnAction(e -> handleButton(text));
                grid.add(btn, j, i);
            }
        }

        VBox root = new VBox(10, display, grid);
        root.setPadding(new Insets(15));
        Scene scene = new Scene(root, 450, 450);
        stage.setScene(scene);
        stage.show();
    }

    private void handleButton(String text) {
        switch (text) {
            case "=":
                try {
                    double result = evaluate(input.toString());
                    display.setText(String.valueOf(result));
                    input.setLength(0);
                    input.append(result);
                } catch (Exception e) {
                    display.setText("Error");
                    input.setLength(0);
                }
                break;

            case "C":
                input.setLength(0);
                display.clear();
                break;

            case "DEL":
                if (input.length() > 0)
                    input.deleteCharAt(input.length() - 1);
                display.setText(input.toString());
                break;

            case "π":
                input.append(Math.PI);
                display.setText(input.toString());
                break;

            case "e":
                input.append(Math.E);
                display.setText(input.toString());
                break;

            case "sin":
            case "cos":
            case "tan":
            case "sqrt":
            case "log":
            case "pow":
                input.append(text).append("(");
                display.setText(input.toString());
                break;

            default:
                input.append(text);
                display.setText(input.toString());
        }
    }

    // --- Expression Evaluation Logic ---
    private double evaluate(String expression) {
        expression = expression.replaceAll("sin", "s")
                .replaceAll("cos", "c")
                .replaceAll("tan", "t")
                .replaceAll("sqrt", "q")
                .replaceAll("log", "l")
                .replaceAll("pow", "p");
        return eval(expression);
    }

    private double eval(String expr) {
        return new Object() {
            int pos = -1, ch;

            void nextChar() { ch = (++pos < expr.length()) ? expr.charAt(pos) : -1; }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < expr.length()) throw new RuntimeException("Unexpected: " + (char) ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();

                double x;
                int startPos = this.pos;

                if (eat('(')) {
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(expr.substring(startPos, this.pos));
                } else if (ch >= 'a' && ch <= 'z') {
                    while (ch >= 'a' && ch <= 'z') nextChar();
                    String func = expr.substring(startPos, this.pos);
                    x = parseFactor();

                    switch (func) {
                        case "s": x = Math.sin(Math.toRadians(x)); break;
                        case "c": x = Math.cos(Math.toRadians(x)); break;
                        case "t": x = Math.tan(Math.toRadians(x)); break;
                        case "q": x = Math.sqrt(x); break;
                        case "l": x = Math.log10(x); break;
                        case "p": x = Math.pow(x, parseFactor()); break;
                        default: throw new RuntimeException("Unknown function: " + func);
                    }
                } else {
                    throw new RuntimeException("Unexpected: " + (char) ch);
                }

                return x;
            }
        }.parse();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
