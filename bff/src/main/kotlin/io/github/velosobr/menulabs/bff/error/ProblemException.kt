package io.github.velosobr.menulabs.bff.error

class ProblemException(val problem: Problem) : RuntimeException(problem.code.name)
