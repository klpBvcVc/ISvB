# Практическая работа №3-4

Типы данных, арифметика и корректный расчёт показателей (`OrderCalculator`).

Пакет называется `ru.edu.pr01`.

[Отчёт](REPORT.md) · [Решения](DECISIONS.md) · [Проверки](checks.txt)

## Сборка и запуск

Проверено на JDK 17. Подойдёт и JDK 21.

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out ru.edu.pr01.SelfCheck
```

Windows: `run_selfcheck.bat`.

Расчёт заказа с вводом значений с клавиатуры:

```bash
java -cp out ru.edu.pr01.OrderCalculator
```

## Состав

- `src/ru/edu/pr01` исходный код
- `data/sample.csv` контрольные значения (формат `quantity;unitPrice;discountPercent;expected`)
- `diagrams/` Activity-диаграмма и диаграмма классов (.dot и .png)
- `DECISIONS.md` решения и ответы на вопросы
