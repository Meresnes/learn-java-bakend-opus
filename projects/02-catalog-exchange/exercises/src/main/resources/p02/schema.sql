-- МИНИ-ПРОЕКТ 2, ЭТАП 1. Схема справочника.
-- Описание этапа: projects/02-catalog-exchange/README.md → «Этап 1»
-- Проверка:       ./gradlew :p02-catalog-exchange:test --tests "*Stage1*"
--
-- Первые три команды готовы: они пересоздают пустую схему p02. Их не трогай.
DROP SCHEMA IF EXISTS p02 CASCADE;
CREATE SCHEMA p02;
SET search_path TO p02;

-- ЭТАП 1. Ниже опиши таблицы publishers и books.
-- твой код здесь ↓
