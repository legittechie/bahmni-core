# Java 8 for bahmni-core

This project requires **JDK 1.8** (see root `README.md`).

## If you see "Unable to locate a Java Runtime"

### Option A — Project-local JDK (no sudo)

```bash
mkdir -p .jdk && curl -fsSL \
  "https://api.adoptium.net/v3/binary/latest/8/ga/mac/x64/jdk/hotspot/normal/eclipse" \
  -o /tmp/temurin8.tar.gz \
  && tar -xzf /tmp/temurin8.tar.gz -C .jdk
source scripts/ensure-java8.sh   # note: must use source/dot, not execute
java -version
```

### Option B — Homebrew (requires password)

```bash
brew install --cask temurin@8
export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)
```

Remove broken symlink if `brew install openjdk@8` was never completed:

```bash
sudo rm /Library/Java/JavaVirtualMachines/openjdk-8.jdk   # only if it points to missing path
```

## Run billing tests

```bash
source scripts/ensure-java8.sh
./mvnw -pl bahmnicore-api,bahmnicore-omod -am test \
  -Dtest=BillingConfigServiceTest,BillingVisitCloseValidatorTest,BahmniVisitControllerTest \
  -DfailIfNoTests=false
```
