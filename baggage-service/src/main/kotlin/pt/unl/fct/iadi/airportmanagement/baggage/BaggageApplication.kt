package pt.unl.fct.iadi.airportmanagement.baggage

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cloud.openfeign.EnableFeignClients

@EnableFeignClients
@SpringBootApplication
class BaggageApplication

fun main(args: Array<String>) {
    runApplication<BaggageApplication>(*args)
}
