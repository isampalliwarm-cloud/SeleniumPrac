---
sessionId: session-261220-055310-12q1
---

# Requirements

### Goal
Add a Jenkins CI/CD pipeline that builds the existing Java 11 Selenium project on repository pushes, then deploys and runs its browser-automation bundle on a configured Linux VM.

### Scope
- Add a root `Jenkinsfile` using a Declarative Pipeline; configure Jenkins as a GitHub Multibranch Pipeline with a repository webhook so pushed commits trigger builds.
- Build and verify `Selenium/pom.xml` with Java 11 and prepare a runnable bundle containing the project JAR and runtime dependencies.
- After a successful build, transfer the bundle to a Linux VM over SSH using Jenkins-managed credentials and execute `org.example.seleniuminterview.SeleniumInterviewExamples`.
- Keep `.github/workflows/ci.yml` intact; Jenkins is an additional pipeline.
- Treat the deployment as a Selenium automation runner, not a web service. The VM must have Java 11, Chrome, and the network access needed by Selenium Manager, or an explicitly configured Grid.

### Acceptance Criteria
- A GitHub push triggers the Jenkins pipeline through the configured webhook.
- The pipeline runs `mvn -B -f Selenium/pom.xml clean verify` and produces a deployable artifact bundle containing required runtime dependencies.
- Jenkins deploys only after the build succeeds, uses an SSH credential stored in Jenkins rather than source-controlled secrets, and runs the headless local-demo example on the VM.
- Build or remote execution failures make the Jenkins run fail visibly; deployment host, user, and destination directory are configured outside committed source.

# Technical Design

### Current Implementation
`Selenium/pom.xml` targets Java 11 and declares Selenium Java 4.55.0. Its default Maven JAR does not bundle runtime dependencies, and the project has no `src/test` tests, Jenkinsfile, or VM deployment configuration. `SeleniumInterviewExamples.main` runs headless Chrome against a local demo server; the README documents this standalone run mode. `.github/workflows/ci.yml` already provides a separate GitHub Actions build and remains unchanged.

### Key Decisions
- Use a root-level Declarative `Jenkinsfile` and a Jenkins Multibranch Pipeline connected to the GitHub repository webhook. This keeps pipeline logic version-controlled and triggers CI on pushed commits.
- Build a distribution containing the application JAR and Maven runtime dependencies, rather than copying the default JAR alone, which cannot run standalone.
- Deploy the Selenium runner to the selected Linux VM over SSH and launch `org.example.seleniuminterview.SeleniumInterviewExamples`; this uses the existing headless local demo instead of depending on the external page used by `Main`.
- Keep SSH key material in a Jenkins credential (for example, credential ID `selenium-vm-ssh`); pass the destination host, user, and directory through Jenkins job configuration or environment variables.

### Proposed Changes
Add or configure Maven packaging in `Selenium/pom.xml` to stage the app JAR and runtime dependencies into a predictable distribution directory. Add `Jenkinsfile` stages for checkout, Java 11/Maven build and verification, artifact archiving, and SSH deployment followed by remote execution. Jenkins requires a Java 11/Maven-capable agent and the SSH Agent plugin (or equivalent credential binding); the VM requires Java 11 and Chrome. No browser tests are implied by Maven `verify` because the repository has no test framework; the deployed headless example provides the browser execution check.

### Architecture Diagram
```mermaid
graph LR
GH[GitHub push] -->|webhook| J[Jenkins Multibranch Pipeline]
J -->|checkout and build| M[Maven Java 11 agent]
M -->|JAR and runtime libraries| A[Archived bundle]
A -->|SSH using Jenkins credential| VM[Linux VM]
VM -->|headless Chrome| S[Selenium local-demo example]
```

### Risks
- The VM needs a compatible Chrome installation and Selenium Manager must be able to obtain a matching driver, unless the run is configured to use Selenium Grid.
- The project has no automated test suite; Maven verification currently checks compilation and packaging rather than browser behavior.
- VM deployment details and Jenkins credential provisioning are environment-specific and must be supplied during Jenkins job setup; secrets must not be added to the `Jenkinsfile`.

# Testing

### Validation Approach
- Run `mvn -B -f Selenium/pom.xml clean verify` and confirm the distribution contains the application JAR and required runtime libraries.
- Validate the Declarative Pipeline syntax with the Jenkins Pipeline linter in the configured Jenkins instance.
- Run a pipeline from a pushed commit and confirm the SSH deployment and headless local-demo execution succeed on the VM.

### Edge Cases
- Confirm missing or invalid SSH credentials, unreachable VM, missing Chrome, and failed remote execution produce a failed Jenkins build rather than a false success.
- Confirm Maven verification does not report browser behavior as covered when no test framework or test sources exist.

# Delivery Steps

### ! Step 1: Prepare a deployable Selenium runtime bundle
The Maven module produces a predictable bundle with the application JAR and all runtime dependencies needed on the VM.
- Update `Selenium/pom.xml` to stage the built JAR and runtime dependencies in a dedicated distribution directory.
- Use `org.example.seleniuminterview.SeleniumInterviewExamples` as the documented executable entry point for the headless local-demo run.
- Validate the bundle after `mvn -B -f Selenium/pom.xml clean verify` and confirm the runtime classpath is complete.

### ✓ Step 2: Add the push-triggered Jenkins CI pipeline
A root `Jenkinsfile` checks out each pushed revision, verifies the Maven project, and archives the runtime bundle.
- Add Declarative Pipeline stages for checkout, Java 11/Maven setup, `clean verify`, and bundle archiving.
- Configure the Jenkins Multibranch Pipeline and GitHub webhook to discover the root `Jenkinsfile` and trigger on pushes.
- Confirm a Jenkins build is marked failed when Maven verification fails; retain `.github/workflows/ci.yml` unchanged.

### ! Step 3: Deploy and execute the bundle on the Linux VM
Successful Jenkins builds transfer the bundle securely to the configured VM and run the existing headless Selenium example.
- Add the SSH deployment and remote execution stages to `Jenkinsfile`, using a Jenkins-managed SSH credential and externally configured host/user/path values.
- Prepare the VM with Java 11 and Chrome, and ensure Selenium Manager can reach its driver source or configure an available Selenium Grid.
- Validate deployment and remote execution from a push-triggered Jenkins run; confirm connection or browser failures fail the pipeline.