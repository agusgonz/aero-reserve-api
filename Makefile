.PHONY: up up-db down logs build test lint format clean

up:
	docker compose up -d --build

up-db:
	docker compose up -d db

down:
	docker compose down

logs:
	docker compose logs -f api

build:
	./gradlew clean bootJar

test:
	./gradlew test jacocoTestReport

lint:
	./gradlew spotlessCheck

format:
	./gradlew spotlessApply

clean:
	./gradlew clean
	docker compose down -v
