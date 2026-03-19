SRC_DIR = src/main/java
TEST_DIR = src/test/java
BUILD_DIR = build
CLASSES_GRAPH = $(BUILD_DIR)/graph/classes
CLASSES_ALGO = $(BUILD_DIR)/algo/classes
MAIN_CLASS=Main
TEST_CLASSES_DIR = $(BUILD_DIR)/test/classes
LIB_DIR = lib

JAR_GRAPH = s21_graph.jar
JAR_GRAPH_ALGO = s21_graph_algorithms.jar

JUNIT_VERSION = 1.10.2
JUNIT_JAR = $(LIB_DIR)/junit-platform-console-standalone-$(JUNIT_VERSION).jar

JACOCO_VERSION = 0.8.12
JACOCO_JAR = $(LIB_DIR)/jacocoagent-$(JACOCO_VERSION).jar
JACOCO_CLI_JAR = $(LIB_DIR)/jacococli-$(JACOCO_VERSION).jar
JACOCO_REPORT_DIR = $(BUILD_DIR)/jacoco-report
JACOCO_EXEC_FILE = $(BUILD_DIR)/jacoco.exec

MAVEN_REPO = https://repo1.maven.org/maven2

# Цели
.PHONY: all clean test s21_graph s21_graph_algorithms coverage

###############################################################################
# all:
###############################################################################
all: s21_graph s21_graph_algorithms

###############################################################################
# s21_graph:
###############################################################################
s21_graph: $(JAR_GRAPH)

$(JAR_GRAPH): $(CLASSES_GRAPH)
	@echo "▶ Creating JAR: $(JAR_GRAPH)..."
	jar cf $(JAR_GRAPH) -C $(CLASSES_GRAPH) .
	@echo "✓ Created $(JAR_GRAPH)"

$(CLASSES_GRAPH):
	mkdir -p $(CLASSES_GRAPH)
	@echo "▶ Compiling graph module..."
	javac -d $(CLASSES_GRAPH) -sourcepath $(SRC_DIR) \
		$(shell find $(SRC_DIR) -name "*.java" | grep -v "algorithms")

###############################################################################
# s21_graph_algorithms:
###############################################################################
s21_graph_algorithms: $(JAR_GRAPH_ALGO)

$(JAR_GRAPH_ALGO): $(CLASSES_ALGO) $(JAR_GRAPH)
	@echo "▶ Creating JAR: $(JAR_GRAPH_ALGO)..."
	jar cf $(JAR_GRAPH_ALGO) -C $(CLASSES_ALGO) .
	@echo "✓ Created $(JAR_GRAPH_ALGO)"

$(CLASSES_ALGO): $(CLASSES_GRAPH)
	mkdir -p $(CLASSES_ALGO)
	@echo "▶ Compiling graph_algorithms module..."
	javac -d $(CLASSES_ALGO) \
		-cp $(CLASSES_GRAPH) \
		-sourcepath $(SRC_DIR) \
		$(shell find $(SRC_DIR) -path "*algorithms*.java")

###############################################################################
# run:
###############################################################################
run: all
	@echo "▶ Running..."
	java -cp "$(CLASSES_GRAPH):$(CLASSES_ALGO)" $(MAIN_CLASS)
	@echo "✓ Application finished"

###############################################################################
# clean: удаление
###############################################################################
clean:
	@echo "▶ Cleaning..."
	rm -rf $(BUILD_DIR) $(JAR_GRAPH) $(JAR_GRAPH_ALGO) $(LIB_DIR)
	@echo "✓ Cleaned"

###############################################################################
# test: компиляция и запуск тестов
###############################################################################
test: all compile-tests
	@echo "▶ Running tests..."
	java -cp "$(JUNIT_JAR):$(TEST_CLASSES_DIR):$(CLASSES_GRAPH):$(CLASSES_ALGO)" \
		org.junit.platform.console.ConsoleLauncher execute \
		--scan-classpath=$(TEST_CLASSES_DIR) \
		--include-classname=".*Tests?"
	@echo "✓ Tests completed"

compile-tests: $(TEST_CLASSES_DIR) $(JUNIT_JAR)
	@echo "▶ Compiling tests..."
	javac -d $(TEST_CLASSES_DIR) \
		-cp "$(CLASSES_GRAPH):$(CLASSES_ALGO):$(JUNIT_JAR)" \
		-sourcepath $(TEST_DIR) \
		$(shell find $(TEST_DIR) -name "*.java")

$(TEST_CLASSES_DIR):
	mkdir -p $(TEST_CLASSES_DIR)

###############################################################################
# coverage: запуск тестов с измерением покрытия
###############################################################################
coverage: all compile-tests test-deps
	@echo "▶ Running tests with JaCoCo..."
	mkdir -p $(JACOCO_REPORT_DIR)

	java -javaagent:$(JACOCO_JAR)=destfile=$(JACOCO_EXEC_FILE),output=file \
		-cp "$(JUNIT_JAR):$(TEST_CLASSES_DIR):$(CLASSES_GRAPH):$(CLASSES_ALGO)" \
		org.junit.platform.console.ConsoleLauncher execute \
		--scan-classpath=$(TEST_CLASSES_DIR) \
		--include-classname=".*Tests?" \
		--details=tree
	@echo "✓ Tests completed. Coverage data saved to $(JACOCO_EXEC_FILE)"
	@$(MAKE) coverage-report

$(JACOCO_REPORT_DIR):
	mkdir -p $(JACOCO_REPORT_DIR)

.PHONY: coverage-report test-deps

coverage-report:
	@echo "▶ Generating coverage report..."
	@if [ ! -f "$(JACOCO_CLI_JAR)" ]; then \
		echo "JaCoCo CLI not found. Downloading..."; \
		curl -L -o $(JACOCO_CLI_JAR) $(MAVEN_REPO)/org/jacoco/org.jacoco.cli/$(JACOCO_VERSION)/org.jacoco.cli-$(JACOCO_VERSION)-nodeps.jar; \
	fi
	java -jar $(JACOCO_CLI_JAR) report $(JACOCO_EXEC_FILE) \
		--classfiles $(CLASSES_GRAPH) \
		--classfiles $(CLASSES_ALGO) \
		--sourcefiles $(SRC_DIR) \
		--html $(JACOCO_REPORT_DIR) \
		--name "Graph Project Coverage"
	@echo "✓ Report generated: $(JACOCO_REPORT_DIR)/index.html"

# Вспомогательная цель: скачивание зависимостей JUnit5
$(JUNIT_JAR):
	@echo "▶ Downloading JUnit 5..."
	mkdir -p $(LIB_DIR)
	curl -L -o $(JUNIT_JAR) \
		$(MAVEN_REPO)/org/junit/platform/junit-platform-console-standalone/$(JUNIT_VERSION)/junit-platform-console-standalone-$(JUNIT_VERSION).jar
	@echo "✓ JUnit downloaded"

# Вспомогательная цель: скачивание зависимости для покрытия тестов
test-deps:
	@if [ ! -f "$(JACOCO_JAR)" ]; then \
		echo "▶ JaCoCo not found. Downloading..."; \
		mkdir -p $(LIB_DIR); \
		curl -L -o $(JACOCO_JAR) $(MAVEN_REPO)/org/jacoco/org.jacoco.agent/$(JACOCO_VERSION)/org.jacoco.agent-$(JACOCO_VERSION)-runtime.jar; \
	fi
	@echo "✓ Test dependencies ready"

###############################################################################
# clang-format: соответствие стандартам Google Style
###############################################################################
format:
	@echo "▶ Check format..."
	@cp ../../materials/linters/.clang-format ../../src/SimpleNavigator/.clang-format
	find . -type f \( -name "*.java" \) -exec clang-format -n {} +
	@rm -f .clang-format
	@echo "✓ Format check"

do-format:
	@echo "▶ Formating..."
	@cp ../../materials/linters/.clang-format ../../src/SimpleNavigator/.clang-format
	find . -type f \( -name "*.java" \) -exec clang-format -i {} +
	@rm -f .clang-format
	@echo "✓ Formatted"