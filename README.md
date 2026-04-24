# QuizApp

A Java application that polls a quiz API for events, aggregates scores into a leaderboard, and submits the results.

## Prerequisites

- Java 8 or higher
- Gson library (included as gson-2.10.1.jar)

## Setup

1. Ensure Java is installed.
2. Place the gson-2.10.1.jar file in the project directory.

## Compilation

Compile the application using:

javac -cp ".;gson-2.10.1.jar" QuizApp.java

## Running

Run the application with:

java -cp ".;gson-2.10.1.jar" QuizApp

The program will poll the API 10 times, process responses, and submit the leaderboard.

## Features

- Polls quiz API for events
- Builds and sorts leaderboard by total score
- Submits results to the API
- Handles retries for failed polls

## Dependencies

- Gson 2.10.1 for JSON parsing

## Notes

- Registration number is hardcoded; modify REG_NO if needed.
- API endpoint is fixed.