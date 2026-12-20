---
sessionId: session-261220-055310-12q1
---

# Requirements

### Goal
Provide a practical, repository-specific procedure for configuring and running the existing Jenkins build pipeline from a GitHub push.

### Scope
- Expand the Jenkins setup instructions in `Selenium/README.md` to cover Jenkins prerequisites, job creation, push triggers, build execution, and result verification.
- Follow the root `Jenkinsfile` as implemented: it requires the `linux` agent label, Jenkins tools named `Java11` and `Maven3`, runs Maven verification, archives the runtime bundle, and then deploys/runs the Selenium examples on a VM.
- Document Jenkins-only configuration for the deployment environment and credential; do not put secrets or environment-specific VM values in source control.
- Explain that the target is a browser-automation runner, not a web service, and that the VM needs Java 11, Chrome, and Selenium Manager network access or a configured Grid.
- Leave the existing Jenkins pipeline, Maven packaging, and GitHub Actions workflow unchanged unless the procedure reveals a concrete mismatch.

### Acceptance Criteria
- A reader can configure Jenkins from a clean job setup, connect the repository, trigger a push build, and identify a successful or failed run.
- Instructions use the actual pipeline names, paths, command, credential ID, bundle location, and Selenium entry point found in this repository.
- The instructions clearly explain that the current pipeline includes VM deployment and browser execution after Maven verification, so Jenkins deployment settings are required for an end-to-end successful run.
- The guide distinguishes Maven compilation/packaging verification from browser execution and warns against exposing deployment credentials to untrusted branch or pull-request builds.

# Technical Design

### Current Implementation
The root `Jenkinsfile` is already a Declarative Pipeline. It runs on an agent labeled `linux`, selects Jenkins tools named `Java11` and `Maven3`, executes `mvn -B -f Selenium/pom.xml clean verify`, archives `Selenium/target/distribution/**`, then uses the `selenium-vm-ssh` credential and `DEPLOY_HOST`, `DEPLOY_USER`, and `DEPLOY_DIR` to copy the bundle to a VM and run `org.example.seleniuminterview.SeleniumInterviewExamples`. `Selenium/pom.xml` targets Java 11 and stages the application JAR plus runtime dependencies. `Selenium/README.md` already has a short Jenkins setup section that can be expanded. `.github/workflows/ci.yml` remains a separate build workflow.

### Proposed Changes
Expand the existing `## Jenkins CI/CD` section in `Selenium/README.md` into an ordered runbook: prepare Jenkins plugins/tools and a Linux agent; create a GitHub Multibranch Pipeline with the root `Jenkinsfile`; configure the repository webhook; supply deployment environment values and the Jenkins SSH key credential; prepare the VM; push a commit; and inspect stage results, archived artifacts, and remote execution output. Include the manual Maven command and the runtime-bundle command as local checks. Call out the current branch-deployment behavior so operators restrict deployment credentials to trusted branch builds and do not run untrusted pull-request pipeline code with those credentials.

### Risks
- The Jenkins pipeline currently contains a deployment stage for every branch build; a setup guide must not imply that untrusted pull requests are safe to run with the deployment credential.
- The VM must provide a compatible Chrome browser and driver access (through Selenium Manager or Grid); the build agent and VM have distinct responsibilities.
- Maven `verify` checks build and packaging but does not execute the browser examples as a test suite; remote Selenium execution is a later pipeline stage.

# Testing

### Validation Approach
- Cross-check all documented names and paths against `Jenkinsfile`, `Selenium/pom.xml`, and the existing README before publishing the runbook.
- Confirm the documented local command is `mvn -B -f Selenium/pom.xml clean verify` and the bundle path is `Selenium/target/distribution`.
- If a configured Jenkins instance and VM are available, follow the runbook on a trusted branch and confirm the build, archive, SSH transfer, and remote run outcomes match the guide.

### Edge Cases
- Explain the expected failure when the Java/Maven tool names, deployment variables, SSH credential, network access, Chrome, or driver availability are missing.
- Ensure the guide does not claim that a successful Maven build alone proves browser automation succeeded.

# Delivery Steps

### ✓ Step 1: Expand the Jenkins prerequisites and job setup runbook
`Selenium/README.md` explains how to prepare Jenkins and create a push-triggered Multibranch Pipeline for this repository.
- Document the required plugins, `Java11` and `Maven3` tool names, and a Linux agent labeled `linux` with the pipeline's required shell/SSH utilities.
- Explain GitHub branch-source configuration, root script path `Jenkinsfile`, and webhook setup for push events.
- Match each documented setting to the existing Declarative Pipeline and Maven module.

### ✓ Step 2: Document build, deployment, and verification of a push run
The guide walks the reader from a pushed commit through Maven verification, artifact archiving, VM execution, and result checks.
- Describe `mvn -B -f Selenium/pom.xml clean verify`, the `Selenium/target/distribution` bundle, and the Jenkins stages readers should inspect.
- Document `DEPLOY_HOST`, `DEPLOY_USER`, `DEPLOY_DIR`, credential ID `selenium-vm-ssh`, and target VM requirements without exposing secret values.
- Explain trusted-branch and untrusted pull-request credential precautions, plus common build, SSH, and browser-runtime failures.