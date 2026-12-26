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
