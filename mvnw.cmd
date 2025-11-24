@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM    http://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.

@echo off
setlocal enabledelayedexpansion

set DIRNAME=%~dp0
if "%DIRNAME%" == "" set DIRNAME=.

set WRAPPERDIR=%DIRNAME%.mvn\wrapper
set MAVENJAR=%WRAPPERDIR%\maven-wrapper.jar

if not exist "%MAVENJAR%" (
  for /f "tokens=*" %%A in ('findstr /R "^distributionUrl=" %DIRNAME%.mvn\wrapper\maven-wrapper.properties') do set MAVENURL=%%A
  set MAVENURL=!MAVENURL:distributionUrl=!
  set MAVENURL=!MAVENURL:~1!
  
  for /f "tokens=*" %%A in ('findstr /R "^wrapperUrl=" %DIRNAME%.mvn\wrapper\maven-wrapper.properties') do set WRAPPERURL=%%A
  set WRAPPERURL=!WRAPPERURL:wrapperUrl=!
  set WRAPPERURL=!WRAPPERURL:~1!

  if "!MAVENURL!" == "" (
    echo Cannot read maven-wrapper.properties >&2
    exit /b 1
  )

  if not exist "%WRAPPERDIR%" mkdir "%WRAPPERDIR%"

  echo Downloading Maven wrapper from !WRAPPERURL! >&2
  powershell -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; (New-Object System.Net.WebClient).DownloadFile('!WRAPPERURL!', '%MAVENJAR%')"
  if errorlevel 1 (
    echo Failed to download Maven wrapper >&2
    exit /b 1
  )
)

java -cp "%MAVENJAR%" org.apache.maven.wrapper.MavenWrapperMain %*
