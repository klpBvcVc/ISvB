# №15. Каналы уведомлений

[Отчёт PDF](REPORT.pdf) · [Код](src/ru/edu/pr12) · [Решения и ответы](DECISIONS.md) · [Проверки (31)](checks.txt) · [CSV](data/sample.csv)

Отделить выбор канала от проверки адресата и отправки уведомления. Проверить поведение сервиса на подставном канале.

**Вариант 13.** До знака @ должно быть не меньше трёх символов. Пустая правая часть, пробелы и повторный разделитель отклоняются. Для SMS требуется плюс и минимум десять цифр. addEmailLocalPartTest(email) возвращает длину допустимой левой части или -1 для отклонённого адреса.

## Запуск

В папке проекта на JDK 21 запустите в PowerShell

~~~powershell
.\run_selfcheck.bat
.\run_selfcheck.bat --interactive
~~~

В Linux и macOS используйте sh run_selfcheck.sh с теми же аргументами. Первая команда запускает проверки, вторая читает данные с клавиатуры. Пустая строка или exit завершают сеанс.

Канал EMAIL, SMS или INTERNAL, затем адресат и непустое сообщение.

~~~text
EMAIL;ab@example.com;Hi
EMAIL;abc@example.com;Hi
exit
~~~

**Пример результата.** Для ab@example.com сервис возвращает invalid recipient. При замене на abc@example.com тот же канал возвращает успешный результат.

## Диаграммы

[Алгоритм в DOT](diagrams/activity.dot) · [Классы в DOT](diagrams/class.dot)

![Диаграмма деятельности](diagrams/activity.png)

![Диаграмма классов](diagrams/class.png)
