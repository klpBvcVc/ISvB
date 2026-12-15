# №8. Заявка на командировку

Заявка хранит код, даты, текущее состояние и причину отказа. Команды для одного кода выполняются последовательно. При ошибке сервис выводит номер строки и продолжает обработку.

[Код](src/ru/edu/pr05) · [Решения и ответы](DECISIONS.md) · [48 проверок](checks.txt) · [Исходный CSV](data/sample.csv) · [Сценарии для показа](data/demo.csv)

## Как запустить

Из папки `pr8` на JDK 17 или новее выполните `.\run_selfcheck.bat` в Windows или `sh run_selfcheck.sh` в Linux и macOS. После компиляции и тестов запустите любой пример.

```sh
java "-Dfile.encoding=UTF-8" -cp out ru.edu.pr05.BusinessTripService data/sample.csv
java "-Dfile.encoding=UTF-8" -cp out ru.edu.pr05.BusinessTripService data/demo.csv
```

Файл в UTF-8 начинается с `id;start;end;action`. Даты записываются в формате `ГГГГ-ММ-ДД`. Для повторной команды укажите тот же код и обе исходные даты. Аргумент команды идёт после двоеточия, например `REJECT:Нет бюджета` или `COMPLETE:2026-10-13`. Поля не должны содержать точку с запятой.

На исходных данных T-01 переходит в `SUBMITTED`. В строке 3 окончание T-02 предшествует началу, поэтому заявка не создаётся.

## Таблица переходов

| Исходное состояние | Команда | Новое состояние | Дополнительное условие |
|---|---|---|---|
| DRAFT | submit | SUBMITTED | Код и даты проверены при создании |
| SUBMITTED | approve | APPROVED | - |
| SUBMITTED | reject | REJECTED | От 10 символов после удаления крайних пробелов |
| DRAFT, SUBMITTED, APPROVED | cancel | CANCELLED | - |
| APPROVED | complete | COMPLETED | Текущая дата строго позже окончания |

Из `REJECTED`, `CANCELLED` и `COMPLETED` нет исходящих переходов. Тест перебирает все 30 сочетаний шести состояний и пяти команд.

## Вариант 6 и граничные проверки

В задании указана дополнительная проверка дат с параметром 35. В этой реализации поездка длится максимум **35 календарных дней**, включая дни отъезда и возвращения.

| Ввод или действие | Результат проверки |
|---|---|
| Начало и конец совпадают | Допускается, один день |
| 10 октября - 13 ноября 2026 года | Допускается, 35 дней |
| 10 октября - 14 ноября 2026 года | Отказ, 36 дней |
| Дата 30 февраля | Ошибка формата календарной даты |
| Причина из 9 символов | Отказ, статус SUBMITTED сохранён |
| Причина из 10 символов | Переход в REJECTED |
| Завершение в последний день | Отказ, статус APPROVED сохранён |
| Завершение на следующий день | Переход в COMPLETED |

## Обработка команды

```mermaid
flowchart TD
    A([Прочитать строку]) --> B{Верны поля и формат дат?}
    B -->|Нет| X[Сообщить ошибку без изменения реестра]
    B -->|Да| C{Код известен?}
    C -->|Да| D{Даты совпадают с заявкой?}
    C -->|Нет| E{Задан код и срок от 1 до 35 дней?}
    D -->|Нет| X
    E -->|Нет| X
    E -->|Да| F[Создать черновик]
    F --> G{Команда разрешена для статуса?}
    D -->|Да| G
    G -->|Нет| X
    G -->|Да| H{Какая команда?}
    H -->|reject| I{В причине хотя бы 10 символов?}
    H -->|complete| J{Текущая дата позже окончания?}
    H -->|submit, approve, cancel| K[Изменить статус]
    I -->|Нет| X
    J -->|Нет| X
    I -->|Да| L[Сохранить причину]
    L --> K
    J -->|Да| K
    K --> M[Зарегистрировать новую заявку и вывести статус]
    M --> N([Конец обработки строки])
    X --> N
```

## Диаграмма классов

```mermaid
classDiagram
    class BusinessTrip {
        -String id
        -LocalDate start
        -LocalDate end
        -TripStatus status
        -String rejectionReason
        +submit()
        +approve()
        +reject(String)
        +cancel()
        +complete(LocalDate)
        +getStatus() TripStatus
        -require(TripStatus)
    }
    class TripStatus {
        <<enumeration>>
        DRAFT
        SUBMITTED
        APPROVED
        REJECTED
        CANCELLED
        COMPLETED
    }
    class BusinessTripService {
        -Map trips
        +create(String, LocalDate, LocalDate) BusinessTrip
        +findByStatus(TripStatus) List
        +applyRow(String) BusinessTrip
        +main(String[] args)
    }
    BusinessTripService "1" o-- "0..*" BusinessTrip
    BusinessTrip --> "1" TripStatus
    SelfCheck ..> BusinessTripService
    SelfCheck ..> BusinessTrip
```
