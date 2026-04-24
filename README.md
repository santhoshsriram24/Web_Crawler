# Web Crawler

A multithreaded Java web crawler that visits real web pages, aggregates popular word counts, avoids revisiting duplicate URLs, and records profiling data for annotated methods.

## Features

- Parallel crawling using ForkJoinPool.
- Thread-safe URL deduplication so each URL is attempted once.
- Configurable crawl depth, timeout, ignored URLs, and ignored words.
- JSON configuration loading and JSON crawl result output.
- Dynamic-proxy profiler for methods annotated with @Profiled.

## Project Structure

- Source code: src/main/java/com/udacity/webcrawler
- Tests: src/test/java/com/udacity/webcrawler
- Sample config: src/main/config/sample_config.json
- Build artifact: target/udacity-webcrawler-1.0.jar

## Prerequisites

- Java 11 or newer.
- Maven.

Note: If Maven is not installed globally, you can use the local Maven binary in .tools/apache-maven-3.9.9/bin/mvn.cmd.

## Build and Test

From project root:

### Using local Maven

```powershell
& ".\.tools\apache-maven-3.9.9\bin\mvn.cmd" test
& ".\.tools\apache-maven-3.9.9\bin\mvn.cmd" package
```

### Using global Maven

```powershell
mvn test
mvn package
```

## Run the Crawler

```powershell
java -cp target/udacity-webcrawler-1.0.jar com.udacity.webcrawler.main.WebCrawlerMain src/main/config/sample_config.json
```

## Output Files

- Crawl result JSON: target/crawl-result.json
- Profiling output: target/profile.txt

Example output format:

{
	"wordCounts": {
		"example": 6,
		"domain": 5
	},
	"urlsVisited": 2
}

## Rubric-Oriented Behavior

- Stops expanding new URLs after timeoutSeconds.
- Uses concurrent data structures to prevent duplicate URL visits.
- Sorts top word counts with Stream API.
- Profiles only @Profiled methods and records time even on exceptions.
- Writes configuration and result data using safe file I/O patterns.

## GitHub Repository

https://github.com/santhoshsriram24/Web_Crawler.git
