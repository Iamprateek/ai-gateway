MVN := $(shell if [ -x ./mvnw ]; then printf '%s' './mvnw'; elif command -v mvn >/dev/null 2>&1; then printf '%s' 'mvn'; fi)
FEATURE_EVAL_TESTS := $(shell find src/test/java -type f -name '*EvalTest.java' 2>/dev/null)

.PHONY: test eval eval-support-test check-maven

check-maven:
	@if [ -z "$(MVN)" ]; then \
		echo "Maven is unavailable. Add ./mvnw or install Maven so 'mvn' is on PATH."; \
		exit 2; \
	fi

test: check-maven
	$(MVN) test

eval-support-test: check-maven
	$(MVN) test -Dtest=EvalSuiteTest

eval: check-maven
	@if [ -z "$(FEATURE_EVAL_TESTS)" ]; then \
		echo "No feature evals found. Add a test named '*EvalTest.java' with its feature."; \
		exit 2; \
	fi
	$(MVN) test -Dtest='*EvalTest' -Dsurefire.failIfNoSpecifiedTests=true
