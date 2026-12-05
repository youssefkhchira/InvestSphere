#!/usr/bin/env bash
set -u
check() { if command -v "$1" >/dev/null 2>&1; then printf 'OK   %-12s %s\n' "$1" "$("$1" --version 2>&1 | head -n1)"; else printf 'MISS %-12s %s\n' "$1" "$2"; fi; }
check java 'Install JDK 25 (SDKMAN or your distro package source)'
check mvn 'Install Apache Maven 3.9+ (Ubuntu: sudo apt install maven)'
check node 'Install Node.js 22.22.3+ / supported Angular 22 version'
check npm 'Installed with Node.js'
check docker 'Optional: install Docker Engine + Compose plugin'
