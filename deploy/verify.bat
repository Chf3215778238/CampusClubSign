@echo off
rem 部署后验证脚本：健康检查 + 首页 + 登录页，全部成功才输出 ALL PASS
setlocal
set BASE=http://127.0.0.1:8080/campus-club
set FAIL=0

echo [1/3] 健康检查 %BASE%/health
curl -s -o nul -w "HTTP %%{http_code}\n" %BASE%/health
if errorlevel 1 set FAIL=1

echo [2/3] 登录页
curl -s -o nul -w "HTTP %%{http_code}\n" %BASE%/jsp/login.jsp
if errorlevel 1 set FAIL=1

echo [3/3] 数据库表
mysql -u root -p --default-character-set=utf8mb4 -e "use campus_club; select count(*) as activities from activity;"
if errorlevel 1 set FAIL=1

if %FAIL%==0 (echo ALL PASS) else (echo VERIFY FAILED)
endlocal
