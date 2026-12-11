# Проектирование компьютерной графики — лабораторные работы

Коллекция лабораторных работ по компьютерной графике, реализованных на Java с использованием Swing и Java2D.

Каждая лабораторная работа представляет собой отдельный Gradle-подпроект. Gradle Wrapper является общим для всего репозитория.

## Лабораторные работы

| № | Тема | Проект |
|---|---|---|
| 1 | Цветовые модели CMYK, LAB, RGB | [lab1-color-converter](lab1-color-converter) |
| 2 | Чтение информации из графических файлов | [lab2-image-info](lab2-image-info) |
| 3 | Пороговая обработка и нелинейная фильтрация изображений | [lab3-image-processing](lab3-image-processing) |
| 4 | Базовые растровые алгоритмы | [lab4-rasterization](lab4-rasterization) |
| 5 | Алгоритмы отсечения отрезков и многоугольников | [lab5-clipping](lab5-clipping) |
| 6 | Построение, преобразование и проецирование трехмерных объектов | [lab6-java](lab6-java) |

## Технологии

- Java 21
- Java Swing
- Java2D
- Gradle
- GitHub Actions

## Сборка и запуск

Для запуска приложений необходим JDK 21.

Сборка всех лабораторных работ:

    ./gradlew build

Запуск отдельных приложений:

    ./gradlew :lab1-color-converter:run
    ./gradlew :lab2-image-info:run
    ./gradlew :lab3-image-processing:run
    ./gradlew :lab4-rasterization:run
    ./gradlew :lab5-clipping:run
    ./gradlew :lab6-java:run

В Windows вместо `./gradlew` используется `gradlew.bat`.

## Тестирование

    ./gradlew check

## Запуск через IntelliJ IDEA

1. Открыть корневую папку репозитория.
2. Загрузить Gradle-проект.
3. Установить JDK 21.
4. Запустить главный класс соответствующей лабораторной работы.

## Автор

Купрейчик Павел Леонидович

БГУ, факультет прикладной математики и информатики, 13 группа.