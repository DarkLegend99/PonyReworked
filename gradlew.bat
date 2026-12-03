@echo off
setlocal
set ROOT=%~dp0
set VER=8.1.1
set DIST=%ROOT%.gradle-dist\gradle-%VER%
if not exist "%DIST%\bin\gradle.bat" (
  if not exist "%ROOT%.gradle-dist" mkdir "%ROOT%.gradle-dist"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$u='https://services.gradle.org/distributions/gradle-%VER%-bin.zip'; $z='%ROOT%.gradle-dist\gradle-%VER%-bin.zip'; Invoke-WebRequest -Uri $u -OutFile $z; Expand-Archive -Path $z -DestinationPath '%ROOT%.gradle-dist' -Force"
)
call "%DIST%\bin\gradle.bat" -p "%ROOT%" %*
endlocal
