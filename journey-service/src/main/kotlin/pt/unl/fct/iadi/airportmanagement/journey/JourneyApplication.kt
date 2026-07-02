package pt.unl.fct.iadi.airportmanagement.journey

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cloud.openfeign.EnableFeignClients

@SpringBootApplication
@EnableFeignClients
class JourneyApplication

fun main(args: Array<String>) {
    runApplication<JourneyApplication>(*args)
}
