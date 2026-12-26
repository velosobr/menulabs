package io.github.velosobr.menulabs.bff

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class BffApplication

fun main(args: Array<String>) {
    runApplication<BffApplication>(*args)
}
