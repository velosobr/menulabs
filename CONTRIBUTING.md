# Contributing

Thank you for your interest in MenuLabs.

## What is open today

**Issues are welcome.** Bug reports, questions and ideas all help, in English or Portuguese.

**External pull requests are not accepted yet.** The contribution agreement is still being defined, and code cannot be merged before it exists. This page will change when that happens.

For security problems, follow [SECURITY.md](SECURITY.md) instead of opening an issue.

## Working on the code

Activate the pre-commit hook once per clone:

```sh
git config core.hooksPath .githooks
```

It blocks commits that contain secrets. It uses [Gitleaks](https://github.com/gitleaks/gitleaks#installing) if it is installed, or Docker otherwise.

To test the hook, with both Gitleaks and Docker available:

```sh
.githooks/test/pre-commit.test.sh
```

If a secret reaches GitHub, revoke it, even if a later commit removes it.

## What blocks a merge

Every change enters `main` through a pull request. The `ci-ok` check summarizes these jobs, and it passes only when each one passed or did not apply:

| Job | Runs when | Fails when |
|---|---|---|
| `changes` | Always | The map of areas is wrong |
| `secrets` | Always | Any commit of the pull request contains a secret, even if a later commit removes it |
| `gradle-build` | A Gradle area is affected | The build or a test fails, or a module crosses a boundary |
| `dependency-graph` | A Gradle area is affected | The dependencies cannot be sent to GitHub |
| `dependency-review` | Always | A new dependency has a high or critical vulnerability |
| `design` | `design/` changes | A token is invalid, a color has low contrast, or `tokens.css` is out of date |
| `local-environment` | The backend, `compose.yaml` or `.dockerignore` is affected | An image does not build, or a service does not become healthy |

CodeQL runs separately on every pull request. Medium and low severity findings are shown, but do not block.

On `main`, every area is verified.

## Design tokens

Colors, sizes and times live in `design/menulabs.tokens.json`. After changing it, generate the CSS and run the tests, with Node 22 or later:

```sh
node design/build.mjs
node --test design/build.test.mjs
```

## Personal data

Names, e-mails, phones, addresses and tokens must not reach logs, metrics or traces.

- The log output masks e-mails, phones and CPF numbers. It cannot recognize names or addresses, so never log them.
- `println` and `printStackTrace` fail the build, because they bypass the mask.
- When a request starts to carry a new kind of personal data, add it to `PersonalDataLeakTest`.

## Adding an area to the CI

1. In `.github/scripts/affected-areas.sh`, map the folder to the areas that depend on it. A path that is not in the map affects everything.
2. Add the case to `.github/scripts/test/affected-areas.test.sh` and run it.
3. Gradle areas in the map are built by `gradle-build`. For any other area, add a job to `.github/workflows/ci.yml` and list it in the `needs` of `ci-ok`.
4. Add the language to `.github/workflows/codeql.yml`, and the package manager to `.github/dependabot.yml`.
