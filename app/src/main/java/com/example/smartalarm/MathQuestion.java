
package com.example.smartalarm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class MathQuestion {

    public final String text;
    public final int answer;
    public final List<Integer> options;

    private MathQuestion(String text, int answer,
                         List<Integer> options) {
        this.text = text;
        this.answer = answer;
        this.options = options;
    }

    public static MathQuestion random() {
        Random random = new Random();

        int a;
        int b;
        int answer;
        String operator;

        int type = random.nextInt(3);

        if (type == 0) {
            a = 10 + random.nextInt(90);
            b = 10 + random.nextInt(90);
            answer = a + b;
            operator = "+";
        } else if (type == 1) {
            a = 20 + random.nextInt(80);
            b = 1 + random.nextInt(a);
            answer = a - b;
            operator = "−";
        } else {
            a = 2 + random.nextInt(8);
            b = 11 + random.nextInt(19);
            answer = a * b;
            operator = "×";
        }

        List<Integer> options = new ArrayList<>();
        options.add(answer);

        int[] differences = {1, 2, 3, 5, 10, -1, -2, -3, -5, -10};

        while (options.size() < 4) {
            int wrong = answer
                    + differences[random.nextInt(differences.length)];

            if (wrong >= 0 && !options.contains(wrong)) {
                options.add(wrong);
            }
        }

        Collections.shuffle(options);

        return new MathQuestion(
                a + " " + operator + " " + b + " = ?",
                answer,
                options
        );
    }
}
