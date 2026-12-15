# №8. Согласование командировки

[Отчёт PDF](REPORT.pdf) · [Код](src/ru/edu/pr05) · [Решения и ответы](DECISIONS.md) · [Проверки (32)](checks.txt) · [CSV](data/sample.csv)

Управлять переходами заявки между шестью состояниями и проверить сроки завершения и отмены.

**Вариант 13.** Отменить завершённую поездку можно только в календарный день фактического завершения. Дата завершения может совпадать с датой окончания поездки. BusinessTrip.addCompletionDate(trip) возвращает сохранённую дату вызова complete. До завершения значение отсутствует.

## Запуск

В папке проекта на JDK 21 запустите в PowerShell

~~~powershell
.\run_selfcheck.bat
.\run_selfcheck.bat --interactive
~~~

В Linux и macOS используйте sh run_selfcheck.sh с теми же аргументами. Первая команда запускает проверки, вторая читает данные с клавиатуры. Пустая строка или exit завершают сеанс.

Команды для поездки 10-12 октября 2026 года. Полная запись допускает код и даты перед командой.

~~~text
SUBMIT
APPROVE
COMPLETE:2026-10-12
CANCEL:2026-10-12
exit
~~~

**Пример результата.** После завершения 12 октября отмена 12 октября проходит. Попытка отменить 13 октября оставляет состояние COMPLETED.

## Переходы заявки

| Состояние | Действие | Результат |
|---|---|---|
| DRAFT | submit | SUBMITTED |
| SUBMITTED | approve | APPROVED |
| SUBMITTED | reject с причиной от 10 символов | REJECTED |
| DRAFT, SUBMITTED, APPROVED | cancel | CANCELLED |
| APPROVED | complete в дату окончания или позже | COMPLETED |
| COMPLETED | cancel в день завершения | CANCELLED |

REJECTED и CANCELLED - конечные состояния. Для проверки даты отмены вручную используйте CANCEL:2026-10-12. Без аргумента метод использует дату компьютера.

Полный прогон CSV после сборки выполняется командой

~~~sh
java "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr05.BusinessTripService data/demo.csv
~~~

## Диаграммы

[Алгоритм в DOT](diagrams/activity.dot) · [Классы в DOT](diagrams/class.dot)

![Диаграмма деятельности](diagrams/activity.png)

![Диаграмма классов](diagrams/class.png)
