# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

Minimal Spring Boot 4.2.0 starter project (Java 21, Maven). Only `spring-boot-starter` and `spring-boot-starter-test` are included — no web, data, or other starters yet. The single entry point is `DemoApplication` (`@SpringBootApplication`) in `com.example.demo`; `Demo1` is an empty placeholder class. Config lives in `src/main/resources/application.yaml` (only sets `spring.application.name`).

## Commands

Use the Maven wrapper (no global Maven needed):

- Build + test: `./mvnw clean verify`
- Run the app: `./mvnw spring-boot:run`
- Run all tests: `./mvnw test`
- Run a single test class: `./mvnw test -Dtest=DemoApplicationTests`
- Run a single test method: `./mvnw test -Dtest=DemoApplicationTests#methodName`
- Package jar: `./mvnw package`

No linter or formatter is configured.
