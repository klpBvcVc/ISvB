# Информационные системы в бизнесе

Практические работы №1–8. По ссылкам в таблице открываются отчёты, диаграммы и исходный код. У №1 и №2 одна постановка, как и у №3 и №4, поэтому для каждой пары подготовлен общий отчёт.

| № | Отчёт и диаграммы | Реализация | Самопроверка |
|---|---|---|---:|
| 1–2 | [Управление закупочными заявками](pr1-2/README.md) | [Модель классов](pr1-2/diagrams/classes.png) | [Контрольные ситуации](pr1-2/README.md#контрольные-ситуации) |
| 3–4 | [Расчёт стоимости заказа](pr3-4/REPORT.md) | [OrderCalculator](pr3-4/src/ru/edu/pr01/OrderCalculator.java) | [44 из 44](pr3-4/checks.txt) |
| 5 | [Анализ рабочего времени](pr5/REPORT.md) | [TimesheetAnalyzer](pr5/src/ru/edu/pr02/TimesheetAnalyzer.java) | [56 из 56](pr5/checks.txt) |
| 6 | [Маршрутизация служебных заявок](pr6/REPORT.md) | [ApprovalRouter](pr6/src/ru/edu/pr03/ApprovalRouter.java) | [48 из 48](pr6/checks.txt) |
| 7 | [Корпоративный заказ оборудования](pr7/README.md) | [Order](pr7/src/ru/edu/pr04/Order.java) | [26 из 26](pr7/checks.txt) |
| 8 | [Согласование командировки](pr8/README.md) | [BusinessTrip](pr8/src/ru/edu/pr05/BusinessTrip.java) | [48 из 48](pr8/checks.txt) |

## Запуск

Для программных работ нужен JDK 17 или новее. В каждой папке есть свой набор данных и скрипт компиляции. Сторонние библиотеки не требуются.

В Windows из корня репозитория запустите в PowerShell

```powershell
.\pr3-4\run_selfcheck.bat
.\pr5\run_selfcheck.bat
.\pr6\run_selfcheck.bat
.\pr7\run_selfcheck.bat
.\pr8\run_selfcheck.bat
```

В Linux и macOS выполните `sh pr7/run_selfcheck.sh`, подставив нужную папку.

## Два примера для демонстрации

После самопроверки запустите приложения из корня репозитория.

```sh
java "-Dfile.encoding=UTF-8" -cp pr7/out ru.edu.pr04.OrderService pr7/data/sample.csv
java "-Dfile.encoding=UTF-8" -cp pr8/out ru.edu.pr05.BusinessTripService pr8/data/demo.csv
```

В №7 две строки M01 объединяются в одну. Заказ из трёх мониторов и трёх клавиатур стоит 112 440 ₽. В №8 первая попытка завершить поездку A в последний день отклоняется. На следующий день та же заявка переходит в `COMPLETED`.

[Следующий раздел · практические работы №9–12](pr9-12/README.md)
