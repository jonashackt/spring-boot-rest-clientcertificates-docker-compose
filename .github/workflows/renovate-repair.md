---
name: renovate-repair
description: Repair red Renovate pull requests
on:
  bots: ["renovate[bot]", "renovate-repair[bot]"]
  workflow_run:
    workflows: ["github"]
    types: [completed]
    branches: ["renovate/**"]
if: ${{ github.event.workflow_run.conclusion == 'failure' }}
concurrency:
  group: "gh-aw-${{ github.workflow }}-${{ github.event.workflow_run.head_branch || github.run_id }}-${{ github.event.workflow_run.conclusion }}"
  cancel-in-progress: true
permissions:
  contents: read
  issues: read
  pull-requests: read
  actions: read
timeout-minutes: 30
max-ai-credits: 600
max-turn-cache-misses: 20
engine:
  id: claude
  model: tensorx/qwen4-35b-a3b
  model-catalog: false
  env:
    ANTHROPIC_BASE_URL: https://router.eu.requesty.ai
models:
  providers:
    anthropic:
      models:
        tensorx/qwen4-35b-a3b:
          cost:
            input: "0.00000006"
            output: "0.00000036"
            cache_read: "0.000000003"
network:
  allowed:
    - java
tools:
  bash:
    - "mvn:*"
skills:
  - jonashackt/renovate-repair/skills/dependency-upgrade-repair@v0.1
imports:
  - uses: jonashackt/renovate-repair/shared/renovate-repair.md@v0.1
    with:
      stack: maven
      migrations: majors
      build_cmd: mvn -B install --no-transfer-progress --file pom.xml
      app_description: a Spring Boot Maven multi-module application with client certificate authentication
      protected_excludes: ["/pom.xml", "/server-alice/pom.xml", "/server-tom/pom.xml", "/client-bob/pom.xml", "/docker-network-client/pom.xml"]
safe-outputs:
  threat-detection:
    model: claude-sonnet-5
---

# Renovate repair

Repair the failing Renovate pull request as described in the imported instructions.