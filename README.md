# pulp-elasticsearch-ir
Information Retrieval search engine for academic publications (.bib / DBLP) built with Java, Maven, Docker, and Elasticsearch.

# PULP — Publication Lookup Platform (Java & Elasticsearch)

A university Information Retrieval search engine (**PULP — Publication Lookup Platform**) for indexing, managing, and querying academic publications in BibTeX (`.bib`) format using **Java**, **Maven**, **Docker**, and **Elasticsearch**.

## Overview

PULP indexes bibliographic entries (such as `author`, `title`, `booktitle`/`journal`, `year`, `doi`, and DBLP `biburl`) and supports field-aware preprocessing, index updates/deletions, ranked search (BM25 / relevance scoring), top-K filtering, similar-publication discovery, and a graphical user interface.

## Core Components

- **Entry Point & GUI (`PULP.java`, `GUI.java`):** Application startup and desktop graphical interface for querying, inspecting full publication records, selecting top-K results, and managing entries.
- **Elasticsearch Integration (`ElasticConnection.java`, `ElasticIndex.java`, `ElasticSearch.java`):** Manages cluster connectivity, index creation/updates, document upsert (DOI-based deduplication/re-indexing), deletion, and search execution.
- **Preprocessing & Query Layer (`Preprocessing.java`, `Search.java`):** Handles `.bib` parsing/field-specific preprocessing and query construction (multi-field constraints, boolean/phrase/vector-style queries, year filters, and similar-publication lookup).
- **Containerized Stack (`docker-compose.yml`):** Reproducible local Elasticsearch deployment.
- **Build Configuration (`pom.xml`):** Maven project definition, dependencies, and compiler setup.
- **Datasets & Specs (`DIT-UoP publications.bib`, `test.bib`, `Ekfwnhsh.pdf`):** Department publication dataset, small test file, and course assignment specification (in Greek).

-Start Elasticsearch with Docker:docker compose up -d

-Build the project with Maven:mvn clean compile

## Repository Structure

```text
├── Ekfwnhsh.pdf                 # Assignment specification (in Greek)
├── DIT-UoP publications.bib     # Department publications dataset
├── test.bib                     # Sample BibTeX file for testing
├── docker-compose.yml           # Elasticsearch service definition
├── pom.xml                      # Maven build configuration
├── .gitignore                   # Ignored build/IDE artifacts
├── README.md                    # Project documentation
└── src/
    └── main/
        └── java/
            ├── PULP.java
            ├── GUI.java
            ├── ElasticConnection.java
            ├── ElasticIndex.java
            ├── ElasticSearch.java
            ├── Preprocessing.java
            └── Search.java
