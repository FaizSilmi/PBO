@echo off
cd /d "%~dp0"

echo [1/4] Membersihkan folder bin...
if exist bin rd /s /q bin
mkdir bin

echo [2/4] Mengompilasi semua file Java...
dir /s /b src\*.java > sources.txt
javac -d bin @sources.txt
del sources.txt

echo [3/4] Menyalin file desain (FXML/CSS)...
xcopy "src\com\inventory\views" "bin\com\inventory\views" /E /I /Y

echo [4/4] Menjalankan Aplikasi...
java "-Dprism.order=sw" -cp bin com.inventory.MainApp
pause