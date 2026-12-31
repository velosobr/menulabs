package io.github.velosobr.menulabs.bff.error

class ProblemException(val problem: Problem, val retryAfterSeconds: Long? = null) : RuntimeException(problem.code.name)
