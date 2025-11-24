#!/bin/sh
# Licensed to the Apache Software Foundation (ASF) under one
# or more contributor license agreements.  See the NOTICE file
# distributed with this work for additional information
# regarding copyright ownership.  The ASF licenses this file
# to you under the Apache License, Version 2.0 (the
# "License"); you may not use this file except in compliance
# with the License.  You may obtain a copy of the License at
#
#    http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing,
# software distributed under the License is distributed on an
# "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
# KIND, either express or implied.  See the License for the
# specific language governing permissions and limitations
# under the License.

# This is the Unix shell script for Maven Wrapper
# It is based on https://github.com/apache/maven-wrapper
# See https://maven.apache.org/wrapper/

set -e

DIRNAME=$(cd "$(dirname "$0")" && pwd)
WRAPPERDIR=$(cd "$DIRNAME/../wrapper" 2>/dev/null && pwd)
MAVENJAR="$WRAPPERDIR/maven-wrapper.jar"

if [ ! -r "$MAVENJAR" ]; then
  MAVENURL="$(grep -m1 "^distributionUrl=" "$DIRNAME/maven-wrapper.properties" | cut -d= -f2- | tr -d '\r')"
  WRAPPERURL="$(grep -m1 "^wrapperUrl=" "$DIRNAME/maven-wrapper.properties" | cut -d= -f2- | tr -d '\r')"

  if [ -z "$MAVENURL" ] || [ -z "$WRAPPERURL" ]; then
    echo "Cannot read maven-wrapper.properties" >&2
    exit 1
  fi

  mkdir -p "$WRAPPERDIR"
  echo "Downloading Maven wrapper from $WRAPPERURL" >&2
  if ! command -v wget &> /dev/null && ! command -v curl &> /dev/null; then
    echo "curl and wget not found" >&2
    exit 1
  fi

  if command -v wget &> /dev/null; then
    wget -q -O "$MAVENJAR" "$WRAPPERURL"
  else
    curl -s -o "$MAVENJAR" "$WRAPPERURL"
  fi
fi

exec java -cp "$MAVENJAR" org.apache.maven.wrapper.MavenWrapperMain "$@"
