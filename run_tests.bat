@echo off
echo Запуск тестов для API Яндекс.Самокат
echo.

echo Компиляция проекта...
call mvn clean compile test-compile

if %ERRORLEVEL% neq 0 (
    echo Ошибка при компиляции проекта
    pause
    exit /b 1
)

echo.
echo Запуск тестов...
call mvn test

if %ERRORLEVEL% neq 0 (
    echo Ошибка при запуске тестов
    pause
    exit /b 1
)

echo.
echo Генерация отчета Allure...
call mvn allure:report

echo.
echo Отчет Allure сгенерирован в target/site/allure-maven/index.html
echo.
pause
